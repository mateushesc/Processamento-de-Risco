import java.util.Map;

class FinancialContext {
    private double portfolioValue;
    
    public FinancialContext(Map<String, Object> data, double value) {
        this.portfolioValue = value;
    }
    
    public double getPortfolioValue() { return portfolioValue; }
}

interface RiskStrategy {
    /**
     * Calcula o risco com base em um contexto financeiro.
     * @param context O contexto complexo com dados financeiros.
     * @return Uma string dummy representando o resultado do cálculo.
     */
    String calculateRisk(FinancialContext context);
}

class ValueAtRiskStrategy implements RiskStrategy {
    @Override
    public String calculateRisk(FinancialContext context) {
        double var = context.getPortfolioValue() * 0.05;
        return String.format("[CÁLCULO DUMMY: Value at Risk (VaR)] Risco de %.2f", var);
    }
}

class ExpectedShortfallStrategy implements RiskStrategy {
    @Override
    public String calculateRisk(FinancialContext context) {
        double es = context.getPortfolioValue() * 0.08;
        return String.format("[CÁLCULO DUMMY: Expected Shortfall (ES)] Perda Esperada %.2f", es);
    }
}

class StressTestingStrategy implements RiskStrategy {
    @Override
    public String calculateRisk(FinancialContext context) {
        return "[CÁLCULO DUMMY: Stress Testing] Cenário de crise aplicado. Portfolio está vulnerável.";
    }
}

class RiskProcessor {
    private RiskStrategy currentStrategy;
    private FinancialContext context;

    public RiskProcessor(FinancialContext context) {
        this.context = context;
        this.currentStrategy = new ValueAtRiskStrategy(); 
    }

    public void setStrategy(RiskStrategy strategy) {
        System.out.println(">>> Trocando algoritmo para: " + strategy.getClass().getSimpleName());
        this.currentStrategy = strategy;
    }

    public String executeRiskCalculation() {
        if (currentStrategy == null) {
            return "Erro: Nenhuma estratégia de risco definida.";
        }
        return this.currentStrategy.calculateRisk(this.context);
    }
}

public class DemoStrategy {
    public static void main(String[] args) {
        FinancialContext context = new FinancialContext(Map.of("ticker", "PETR4"), 1000000.0);
        RiskProcessor processor = new RiskProcessor(context);

        System.out.println(processor.executeRiskCalculation());

        processor.setStrategy(new ExpectedShortfallStrategy());
        System.out.println(processor.executeRiskCalculation());

        processor.setStrategy(new StressTestingStrategy());
        System.out.println(processor.executeRiskCalculation());
    }
}