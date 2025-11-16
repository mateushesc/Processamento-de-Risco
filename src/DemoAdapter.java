import java.util.HashMap;

class RespostaAutorizacao {
    private boolean aprovada;
    private String codigoAutorizacao;
    
    public RespostaAutorizacao(boolean aprovada, String codigoAutorizacao) {
        this.aprovada = aprovada;
        this.codigoAutorizacao = codigoAutorizacao;
    }
    
    @Override
    public String toString() {
        return "RespostaAutorizacao [aprovada=" + aprovada + ", codigo=" + codigoAutorizacao + "]";
    }
}

interface ProcessadorTransacoes {
    RespostaAutorizacao autorizar(String cartao, double valor, String moeda);
}

class SistemaBancarioLegado {
    
    public HashMap<String, Object> processarTransacao(HashMap<String, Object> parametros) {
        System.out.println("[LEGADO] Recebido para processamento: " + parametros);
        
        HashMap<String, Object> resposta = new HashMap<>();
        if ((Double)parametros.get("AMOUNT") > 1000) {
            resposta.put("STATUS_CODE", 51);
            resposta.put("AUTH_ID", "N/A");
        } else {
            resposta.put("STATUS_CODE", 0);
            resposta.put("AUTH_ID", "LEGACY_AUTH_789");
        }
        return resposta;
    }
}

class LegadoAdapter implements ProcessadorTransacoes {

    private SistemaBancarioLegado sistemaLegado;

    public LegadoAdapter(SistemaBancarioLegado sistemaLegado) {
        this.sistemaLegado = sistemaLegado;
    }

    @Override
    public RespostaAutorizacao autorizar(String cartao, double valor, String moeda) {
        
        System.out.println("[ADAPTER] Traduzindo requisição moderna para o legado...");
        HashMap<String, Object> parametrosLegado = new HashMap<>();
        
        parametrosLegado.put("CARD_NUMBER_STR", cartao);
        parametrosLegado.put("AMOUNT", valor);
        
        parametrosLegado.put("CURRENCY_INT_CODE", traduzirMoeda(moeda));
        
        parametrosLegado.put("CODIGO_FILIAL_LEGADO", 101);
        
        HashMap<String, Object> respostaLegada = sistemaLegado.processarTransacao(parametrosLegado);
        
        System.out.println("[ADAPTER] Traduzindo resposta legada para moderna...");
        return traduzirResposta(respostaLegada);
    }

    private int traduzirMoeda(String moeda) {
        switch (moeda.toUpperCase()) {
            case "USD": return 1;
            case "EUR": return 2;
            case "BRL": return 3;
            default: return 99;
        }
    }

    private RespostaAutorizacao traduzirResposta(HashMap<String, Object> respostaLegada) {
        boolean aprovada = false;
        if (respostaLegada.get("STATUS_CODE") instanceof Integer && (Integer)respostaLegada.get("STATUS_CODE") == 0) {
            aprovada = true;
        }
        
        String codigoAutorizacao = (String) respostaLegada.getOrDefault("AUTH_ID", "ERRO_LEGADO");
        
        return new RespostaAutorizacao(aprovada, codigoAutorizacao);
    }
}

public class DemoAdapter {
    public static void main(String[] args) {
        ProcessadorTransacoes processador;
        
        SistemaBancarioLegado legado = new SistemaBancarioLegado();
        
        processador = new LegadoAdapter(legado);

        System.out.println("--- Teste 1 (Aprovado) ---");
        RespostaAutorizacao resp1 = processador.autorizar("1234-5678", 500.0, "BRL");
        System.out.println("[CLIENTE] Resposta recebida: " + resp1);
        
        System.out.println("\n--- Teste 2 (Recusado) ---");
        RespostaAutorizacao resp2 = processador.autorizar("9876-5432", 1500.0, "USD");
        System.out.println("[CLIENTE] Resposta recebida: " + resp2);
    }
}