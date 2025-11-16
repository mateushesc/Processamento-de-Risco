import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

class DocumentoFiscal {
    public String xmlContent = "<nfe>...</nfe>";
    public boolean inseridoNoBanco = false;
}

class ValidationContext {
    private int failureCount = 0;
    private List<String> errors = new ArrayList<>();
    
    public void addError(String error) {
        this.failureCount++;
        this.errors.add(error);
        System.out.println("[VALIDATION_ERROR] " + error);
    }
    
    public int getFailureCount() { return failureCount; }
    public List<String> getErrors() { return errors; }
    public boolean hasFailed() { return failureCount > 0; }
}

/**
 * JUSTIFICATIVA (CoR Pattern):
 * Esta é a interface Handler (Validador). Define o contrato
 * para todos os elos da cadeia.
 */
interface Validator {
    /**
     * Tenta validar o documento.
     * @throws ValidationException se a validação falhar
     * @throws TimeoutException se o validador exceder o tempo limite
     */
    void validate(DocumentoFiscal doc, ValidationContext context) throws Exception;

    void rollback(DocumentoFiscal doc);
    
    long getTimeoutMillis();
}

abstract class BaseValidator implements Validator {
    @Override
    public void rollback(DocumentoFiscal doc) {
    }
    
    @Override
    public long getTimeoutMillis() { return 1000; }
}

class SchemaValidator extends BaseValidator {
    @Override
    public void validate(DocumentoFiscal doc, ValidationContext context) throws Exception {
        System.out.println("1. Validando Schema XML...");
        if (doc.xmlContent.contains("erro-schema")) {
            throw new Exception("Falha no Schema XSD.");
        }
    }
}

class CertificadoValidator extends BaseValidator {
    @Override
    public void validate(DocumentoFiscal doc, ValidationContext context) throws Exception {
        System.out.println("2. Validando Certificado Digital...");
        Thread.sleep(100);
    }
}

class RegrasFiscaisValidator extends BaseValidator {
    @Override
    public void validate(DocumentoFiscal doc, ValidationContext context) throws Exception {
        System.out.println("3. Validando Regras Fiscais (Impostos)...");
        if (doc.xmlContent.contains("imposto-erro")) {
            throw new Exception("Cálculo de imposto incorreto.");
        }
    }
}

class DuplicidadeBancoValidator extends BaseValidator {
    @Override
    public void validate(DocumentoFiscal doc, ValidationContext context) throws Exception {
        System.out.println("4. Validando Duplicidade no Banco...");
        doc.inseridoNoBanco = true; 
        System.out.println("   [AÇÃO] Documento inserido no banco para verificação.");
        
        if (doc.xmlContent.contains("duplicado")) {
            throw new Exception("Documento duplicado no banco.");
        }
    }
    
    @Override
    public void rollback(DocumentoFiscal doc) {
        if (doc.inseridoNoBanco) {
            System.out.println("   [ROLLBACK] Revertendo inserção do documento no banco.");
            doc.inseridoNoBanco = false;
        }
    }
}

class SefazValidator extends BaseValidator {
    @Override
    public long getTimeoutMillis() { return 3000; }

    @Override
    public void validate(DocumentoFiscal doc, ValidationContext context) throws Exception {
        System.out.println("5. Validando na SEFAZ (Consulta Online)...");
        Thread.sleep(1500); 
        if (doc.xmlContent.contains("rejeitado-sefaz")) {
            throw new Exception("SEFAZ rejeitou o documento.");
        }
    }
}


class ValidationOrchestrator {
    private List<Validator> chain = new ArrayList<>();
    private static final int CIRCUIT_BREAKER_LIMIT = 3;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    public void addValidator(Validator v) {
        this.chain.add(v);
    }
    
    public ValidationContext execute(DocumentoFiscal doc) {
        ValidationContext context = new ValidationContext();
        List<Validator> rollbacksNeeded = new ArrayList<>();

        for (Validator validator : chain) {
            
            if (context.getFailureCount() >= CIRCUIT_BREAKER_LIMIT) {
                System.out.println("[ORQUESTRADOR] Circuit Breaker ativado. Parando a cadeia.");
                break;
            }

            if (context.hasFailed()) {
                if (validator instanceof RegrasFiscaisValidator || validator instanceof SefazValidator) {
                    System.out.println("[ORQUESTRADOR] Pulando " + validator.getClass().getSimpleName() + " devido a falha anterior.");
                    continue;
                }
            }

            try {
                if (validator instanceof DuplicidadeBancoValidator) {
                    rollbacksNeeded.add(validator);
                }
                
                runWithTimeout(validator, doc, context);
                
            } catch (TimeoutException e) {
                context.addError(validator.getClass().getSimpleName() + " excedeu o timeout de " + validator.getTimeoutMillis() + "ms.");
            } catch (Exception e) {
                context.addError(e.getMessage());
            }
        }

        if (context.hasFailed()) {
            System.out.println("[ORQUESTRADOR] Cadeia falhou. Iniciando Rollback...");
            for (int i = rollbacksNeeded.size() - 1; i >= 0; i--) {
                rollbacksNeeded.get(i).rollback(doc);
            }
        }

        return context;
    }
    
    private void runWithTimeout(Validator v, DocumentoFiscal doc, ValidationContext ctx) throws Exception {
        Callable<Void> task = () -> {
            v.validate(doc, ctx);
            return null;
        };
        Future<Void> future = executor.submit(task);
        try {
            future.get(v.getTimeoutMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw (Exception) e.getCause();
        } catch (TimeoutException e) {
            future.cancel(true);
            throw e;
        }
    }
}


public class DemoChain {
    public static void main(String[] args) {
        ValidationOrchestrator orchestrator = new ValidationOrchestrator();
        orchestrator.addValidator(new SchemaValidator());
        orchestrator.addValidator(new CertificadoValidator());
        orchestrator.addValidator(new RegrasFiscaisValidator());
        orchestrator.addValidator(new DuplicidadeBancoValidator());
        orchestrator.addValidator(new SefazValidator());

        System.out.println("--- CASO 1: Falha na SEFAZ (Teste de Rollback) ---");
        DocumentoFiscal doc1 = new DocumentoFiscal();
        doc1.xmlContent = "<nfe>...rejeitado-sefaz...</nfe>";
        
        ValidationContext result1 = orchestrator.execute(doc1);
        System.out.println("Resultado Final: " + result1.getErrors());
        System.out.println("Documento foi inserido no banco? " + doc1.inseridoNoBanco);

        
        System.out.println("\n--- CASO 2: Falha no Schema (Teste de Skip) ---");
        DocumentoFiscal doc2 = new DocumentoFiscal();
        doc2.xmlContent = "<nfe>...erro-schema...</nfe>";
        
        ValidationContext result2 = orchestrator.execute(doc2);
        System.out.println("Resultado Final: " + result2.getErrors());
    }
}