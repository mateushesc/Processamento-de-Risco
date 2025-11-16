interface EstadoUsina {

    void monitorar(UsinaNuclear usina);
    
    void acionarEmergenciaManual(UsinaNuclear usina);
    
    void entrarManutencao(UsinaNuclear usina);
}

class UsinaNuclear {
    private EstadoUsina estadoAtual;

    private double temperatura;
    private boolean sistemaResfriamentoFalhou;
    
    private long tempoEmAlertaAmareloInicio = 0;

    public UsinaNuclear() {
        this.estadoAtual = new EstadoDesligada();
    }
    
    public void transicionarPara(EstadoUsina novoEstado) {
        System.out.println(">>> TRANSIÇÃO: " + 
            estadoAtual.getClass().getSimpleName() + " -> " + 
            novoEstado.getClass().getSimpleName());
        this.estadoAtual = novoEstado;
        
        if (novoEstado instanceof EstadoAlertaAmarelo) {
            tempoEmAlertaAmareloInicio = System.currentTimeMillis();
        } else {
            tempoEmAlertaAmareloInicio = 0;
        }
    }

    public void monitorar() {
        this.estadoAtual.monitorar(this);
    }
    
    public void acionarEmergenciaManual() {
        this.estadoAtual.acionarEmergenciaManual(this);
    }
    
    public void entrarManutencao() {
        this.estadoAtual.entrarManutencao(this);
    }

    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double t) { this.temperatura = t; }
    public boolean isSistemaResfriamentoFalhou() { return sistemaResfriamentoFalhou; }
    public void setSistemaResfriamentoFalhou(boolean f) { this.sistemaResfriamentoFalhou = f; }
    public long getTempoEmAlertaAmareloInicio() { return tempoEmAlertaAmareloInicio; }
}

abstract class EstadoBase implements EstadoUsina {
    @Override
    public void entrarManutencao(UsinaNuclear usina) {
        usina.transicionarPara(new EstadoManutencao());
    }
    
    @Override
    public void acionarEmergenciaManual(UsinaNuclear usina) {
        System.out.println("Ação de emergência manual não permitida neste estado.");
    }
    
    @Override
    public abstract void monitorar(UsinaNuclear usina);
}

class EstadoDesligada extends EstadoBase {
    @Override
    public void monitorar(UsinaNuclear usina) {
        if (usina.getTemperatura() > 50) {
             usina.transicionarPara(new EstadoOperacaoNormal());
        }
    }
}

class EstadoOperacaoNormal extends EstadoBase {
    @Override
    public void monitorar(UsinaNuclear usina) {
        if (usina.getTemperatura() > 300) {
            usina.transicionarPara(new EstadoAlertaAmarelo());
        }
    }
}

class EstadoAlertaAmarelo extends EstadoBase {
    @Override
    public void monitorar(UsinaNuclear usina) {
        long tempoDecorridoMs = System.currentTimeMillis() - usina.getTempoEmAlertaAmareloInicio();
        
        if (usina.getTemperatura() > 400 && tempoDecorridoMs > 30000) {
            usina.transicionarPara(new EstadoAlertaVermelho());
        } else if (usina.getTemperatura() <= 300) {
            usina.transicionarPara(new EstadoOperacaoNormal());
        }
    }
    
    @Override
    public void acionarEmergenciaManual(UsinaNuclear usina) {
         System.out.println("AVISO: Emergência manual só pode ser ativada em ALERTA VERMELHO.");
    }
}

class EstadoAlertaVermelho extends EstadoBase {
    @Override
    public void monitorar(UsinaNuclear usina) {
        if (usina.isSistemaResfriamentoFalhou()) {
            usina.transicionarPara(new EstadoEmergencia());
        }
    
    }
    
    @Override
    public void acionarEmergenciaManual(UsinaNuclear usina) {
        System.out.println("ACIONAMENTO MANUAL DE EMERGÊNCIA!");
        usina.transicionarPara(new EstadoEmergencia());
    }
}

class EstadoEmergencia extends EstadoBase {
    @Override
    public void monitorar(UsinaNuclear usina) {
        System.out.println("EM EMERGÊNCIA. NENHUMA AÇÃO AUTOMÁTICA POSSÍVEL.");
    }
    
    @Override
    public void entrarManutencao(UsinaNuclear usina) {
        System.out.println("Impossível entrar em manutenção durante EMERGÊNCIA.");
    }
}

class EstadoManutencao extends EstadoBase {
    @Override
    public void monitorar(UsinaNuclear usina) {
        System.out.println("Em manutenção. Ignorando leituras de sensores.");
    }
    
}

public class DemoState {
    public static void main(String[] args) throws InterruptedException {
        UsinaNuclear usina = new UsinaNuclear();
        usina.monitorar();

        usina.setTemperatura(100);
        usina.monitorar();
        
        usina.setTemperatura(350);
        usina.monitorar();
        
        usina.setTemperatura(450);
        System.out.println("Esperando 30s de timer...");
        Thread.sleep(31000); 
        usina.monitorar();
        
        usina.acionarEmergenciaManual();
        usina.monitorar();
    }
}