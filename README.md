# Soluções de Design Patterns (Strategy, Adapter, State, CoR)

> Solução para um conjunto de problemas de design de software, aplicando os padrões Strategy, Adapter, State e Chain of Responsibility com foco nos princípios SOLID.

Este repositório contém as implementações em Java para quatro problemas de design distintos, cada um resolvido com um Padrão de Design (Design Pattern) específico para atender a requisitos complexos, como intercambialidade de algoritmos, integração com sistemas legados, gerenciamento de estados complexos e cadeias de validação robustas.

---

## ⚙️ Estrutura do Código

Para facilitar a compilação e execução, cada questão foi implementada em um único arquivo `.java` que contém a classe de demonstração (`public class Demo...`) e todas as classes e interfaces de suporte (como classes internas ou package-private).

* `DemoStrategy.java`: Solução para a **Questão 1 (Strategy)**.
* `DemoAdapter.java`: Solução para a **Questão 2 (Adapter)**.
* `DemoState.java`: Solução para a **Questão 3 (State)**.
* `DemoChain.java`: Solução para a **Questão 4 (Chain of Responsibility)**.

---

## 🧑‍💻 Como Rodar

### Pré-requisitos

* Java Development Kit (JDK) 11 ou superior instalado e configurado no `PATH` do sistema.

### Instruções

1.  **Salve os arquivos:** Crie os quatro arquivos (`DemoStrategy.java`, `DemoAdapter.java`, `DemoState.java`, `DemoChain.java`) em um mesmo diretório e copie o conteúdo de cada implementação para seu respectivo arquivo.

2.  **Abra um terminal** ou prompt de comando no diretório onde salvou os arquivos.

3.  **Compile todos os arquivos:**
    ```bash
    # Compila todos os arquivos .java no diretório
    javac *.java
    ```

4.  **Execute cada demonstração** individualmente:

    ```bash
    # Para executar a Questão 1 (Strategy)
    java DemoStrategy

    # Para executar a Questão 2 (Adapter)
    java DemoAdapter

    # Para executar a Questão 3 (State)
    java DemoState

    # Para executar a Questão 4 (Chain of Responsibility)
    java DemoChain
    ```

---

## 💡 Decisões de Design e Justificativas (Requisito Principal)

A seguir, detalhamos a justificativa para a escolha de cada padrão de design e como ele se alinha aos princípios SOLID.

### 1. Questão 1: Processamento de Risco (Strategy Pattern)

* **Problema:** O sistema precisa calcular métricas de risco usando diferentes algoritmos (Value at Risk, Expected Shortfall, etc.) que devem ser **intercambiáveis em tempo de execução**.
* **Padrão Escolhido:** **Strategy**

#### Justificativa da Escolha

O problema exige que o *comportamento* (o algoritmo de cálculo) de um objeto (`RiskProcessor`) possa ser alterado dinamicamente. Esta é a definição clássica do **Strategy Pattern**.

1.  **Encapsulamento de Algoritmos:** Cada algoritmo (VaR, ES, Stress Testing) é encapsulado em sua própria classe (uma "Strategy" concreta), todos implementando uma interface comum (`RiskStrategy`).
2.  **Composição sobre Herança:** A classe de "Contexto" (`RiskProcessor`) não herda dos algoritmos. Em vez disso, ela *contém* uma referência à interface `RiskStrategy`.
3.  **Intercambialidade:** Em tempo de execução, podemos injetar qualquer implementação da `RiskStrategy` no `RiskProcessor` (usando `setStrategy()`), alterando dinamicamente seu comportamento de cálculo sem que o cliente (`RiskProcessor`) conheça os detalhes da implementação.

#### Princípios SOLID Aplicados

* **O - Open/Closed Principle (Princípio Aberto/Fechado):** A classe `RiskProcessor` está *fechada* para modificação (não precisamos alterar seu código) mas *aberta* para extensão (podemos adicionar novos algoritmos de risco indefinidamente, apenas criando novas classes que implementam `RiskStrategy`).
* **D - Dependency Inversion Principle (Princípio da Inversão de Dependência):** O `RiskProcessor` (módulo de alto nível) não depende de implementações concretas (módulos de baixo nível). Ambos dependem da abstração (`RiskStrategy`).

---

### 2. Questão 2: Integração Legada (Adapter Pattern)

* **Problema:** Integrar uma interface moderna (`ProcessadorTransacoes`) com uma interface legada incompatível (`SistemaBancarioLegado`) que usa tipos de dados obsoletos (ex: `HashMap`).
* **Padrão Escolhido:** **Adapter**

#### Justificativa da Escolha

O objetivo é fazer duas interfaces incompatíveis trabalharem juntas. O **Adapter Pattern** (ou Wrapper) atua como um "tradutor" intermediário.

1.  **Tradução de Interface:** Criamos uma classe `LegadoAdapter` que **implementa** a interface moderna (`ProcessadorTransacoes`) que o nosso sistema espera.
2.  **Encapsulamento do Legado:** O `LegadoAdapter` **contém** uma instância do sistema legado (`SistemaBancarioLegado`).
3.  **Lógica de Tradução:** Dentro do método `autorizar()`, o Adapter recebe os parâmetros modernos (String, double, String) e é o único responsável por:
    * Convertê-los para o `HashMap` esperado pelo legado.
    * Tratar as restrições (ex: converter "BRL" para o código `3`).
    * Adicionar campos obrigatórios do legado (ex: `CODIGO_FILIAL_LEGADO`).
    * Converter a resposta (`HashMap`) do legado de volta para o objeto moderno (`RespostaAutorizacao`), cumprindo o requisito de bidirecionalidade.

#### Princípios SOLID Aplicados

* **S - Single Responsibility Principle (Princípio da Responsabilidade Única):** A única responsabilidade do `LegadoAdapter` é a *tradução* de dados entre as duas interfaces. O cliente moderno não sabe sobre `HashMaps`, e o legado não precisa ser alterado.
* **O - Open/Closed Principle (Princípio Aberto/Fechado):** O sistema legado e o cliente moderno estão *fechados* para modificação. Introduzimos o Adapter como uma *extensão* que permite a comunicação entre eles.

---

### 3. Questão 3: Usina Nuclear (State Pattern)

* **Problema:** Modelar um objeto (`UsinaNuclear`) que muda radicalmente seu comportamento e regras de transição com base em seu estado interno (DESLIGADA, OPERACAO_NORMAL, ALERTA, etc.).
* **Padrão Escolhido:** **State**

#### Justificativa da Escolha

Gerenciar múltiplos estados e transições complexas usando condicionais (`if/else` ou `switch`) dentro da classe `UsinaNuclear` a tornaria massiva, frágil e violaria o SRP (Princípio da Responsabilidade Única).

O **State Pattern** resolve isso ao encapsular o comportamento de cada estado em seu próprio objeto.

1.  **Encapsulamento de Estado:** Cada estado (ex: `EstadoOperacaoNormal`, `EstadoAlertaAmelo`) é implementado como uma classe separada, implementando a interface `EstadoUsina`.
2.  **Delegação de Comportamento:** A classe de Contexto (`UsinaNuclear`) armazena apenas uma referência ao *estado atual* (`estadoAtual`). Quando um método como `monitorar()` é chamado, a `UsinaNuclear` delega a chamada para o objeto de estado atual.
3.  **Gerenciamento de Transição:** A lógica de transição é de responsabilidade do *próprio estado*. Por exemplo, é o `EstadoOperacaoNormal` que verifica `temperatura > 300°C` e, se verdadeiro, ele mesmo instancia e atribui o `EstadoAlertaAmarelo` à Usina. Isso descentraliza a lógica e a torna coesa.
4.  **Flexibilidade:** O modo "Manutenção" (restrição) é implementado simplesmente como mais um estado (`EstadoManutencao`) que sobrescreve a lógica de monitoramento, sem afetar os outros estados.

#### Princípios SOLID Aplicados

* **S - Single Responsibility Principle (Princípio da Responsabilidade Única):** A classe `UsinaNuclear` é responsável por manter os dados (temperatura, pressão) e seu estado atual. Cada classe `Estado` é responsável *apenas* pela lógica e transições daquele estado específico.
* **O - Open/Closed Principle (Princípio Aberto/Fechado):** Para adicionar um novo estado (ex: `EstadoEvacuacao`) ou alterar a regra de transição do `ALERTA_AMARELO` (ex: `> 450°C`), não precisamos modificar a classe `UsinaNuclear` ou os outros estados. Apenas adicionamos/modificamos a classe de estado relevante.

---

### 4. Questão 4: Validação NF-e (Chain of Responsibility Pattern)

* **Problema:** Aplicar múltiplas regras de validação em cadeia (Schema, Certificado, Fiscal...), com regras complexas de execução (circuit breaker, validações condicionais, rollback e timeouts).
* **Padrão Escolhido:** **Chain of Responsibility (CoR)**

#### Justificativa da Escolha

O **Chain of Responsibility Pattern** é ideal para desacoplar o remetente (o documento) dos receptores (os validadores), permitindo que múltiplos objetos tenham a chance de processar uma solicitação.

1.  **Handlers Desacoplados:** Cada validador (ex: `SchemaValidator`, `SefazValidator`) implementa uma interface comum (`Validator`) e foca em sua única responsabilidade.
2.  **Variação do Padrão (Orquestrador):** Devido às regras de negócio complexas (Circuit Breaker, condicionais, rollback), uma cadeia simples onde `handler1.setNext(handler2)` seria difícil de gerenciar.
    * **Solução:** Usamos uma variação onde um **Orquestrador (`ValidationOrchestrator`)** central gerencia a lista de validadores (a "cadeia").
    * Este orquestrador aplica a lógica de execução:
        * **Circuit Breaker:** Para a execução se `failureCount >= 3`.
        * **Condicionais:** Pula os validadores 3 e 5 se `context.hasFailed()`.
        * **Rollback:** Mantém o controle de validadores que precisam de reversão (como `DuplicidadeBancoValidator`) e os chama em ordem inversa se a cadeia falhar.
        * **Timeouts:** Executa cada validador com um controle de tempo individual.

#### Princípios SOLID Aplicados

* **S - Single Responsibility Principle (Princípio da Responsabilidade Única):** Cada classe `Validator` tem uma única responsabilidade: validar um aspecto específico do documento. O `ValidationOrchestrator` tem a única responsabilidade de *gerenciar a execução* da cadeia.
* **O - Open/Closed Principle (Princípio Aberto/Fechado):** Podemos adicionar novos validadores à cadeia (ex: `ValidadorDeTransportadora`) sem modificar o orquestrador ou os validadores existentes, apenas adicionando o novo validador à lista do orquestrador.