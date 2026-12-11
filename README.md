# Simulador de Conta Bancária em Java

Simulador de uma conta bancária pelo terminal. Cada execução inicia uma conta com saldo de R$ 0,00. É possível depositar, sacar, consultar o saldo e ver o extrato das operações aprovadas.

## Objetivos

- Praticar os fundamentos de Java e a orientação a objetos em um projeto de terminal.
- Separar a leitura e a apresentação de dados das regras bancárias.
- Representar valores monetários com precisão decimal e verificar as regras com testes automatizados.

## Funcionalidades

| Opção | Ação |
| --- | --- |
| `1` | Depositar |
| `2` | Sacar |
| `3` | Consultar saldo |
| `4` | Consultar extrato com o saldo atual |
| `0` | Sair |

O menu informa entradas inválidas e permite tentar novamente. O saldo e os valores do extrato são exibidos no padrão brasileiro.

## Tecnologias e pré-requisitos

- **JDK 21** para compilar e executar o código Java.
- **Apache Maven** disponível no terminal para gerenciar dependências, compilar e executar os testes.
- **JUnit 5** para os testes, baixado pelo Maven.
- **Git** para clonar o repositório e acompanhar as mudanças.
- **IntelliJ IDEA** para abrir e executar o projeto na IDE. O terminal também pode ser usado sozinho.

Confirme com `java -version` e `mvn -version` que o terminal e o Maven estão usando o JDK 21. Na primeira compilação, o Maven precisa de acesso à rede se as dependências ainda não estiverem no cache local.

## Como executar

### Clonar o repositório

O repositório é privado. Use uma conta do GitHub com acesso para clonar via HTTPS.

```bash
git clone https://github.com/OsorioDevx/simulador-conta-bancaria-java.git
cd simulador-conta-bancaria-java
```

### Abrir no IntelliJ IDEA

1. Em **File → Open**, selecione o `pom.xml` da raiz e escolha **Open as Project**.
2. Aguarde a sincronização do Maven. Em **File → Project Structure → Project**, selecione o JDK 21 como **SDK**.
3. Abra `src/main/java/br/com/portfolio/banco/Main.java` e execute `Main.main()` pelo ícone ao lado do método. Digite as opções no console da IDE.

[Guia do IntelliJ IDEA para projetos Maven](https://www.jetbrains.com/help/idea/maven-support.html#open_maven_project)

### Compilar e executar no terminal

Execute os comandos na raiz do projeto.

```bash
mvn compile
java -cp target/classes br.com.portfolio.banco.Main
```

A opção `-cp` indica ao Java onde encontrar as classes compiladas pelo Maven.

### Executar os testes

```bash
mvn test
```

O Maven executa `ContaBancariaTest` e grava os relatórios em `target/surefire-reports/`.

## Exemplo de uso

| Etapa | Seleção e valor | Resultado | Saldo |
| --- | --- | --- | ---: |
| Iniciar | — | Conta criada | R$ 0,00 |
| Depositar | `1`, depois `200,00` | Depósito aprovado | R$ 200,00 |
| Sacar | `2`, depois `75,00` | Saque aprovado | R$ 125,00 |
| Sacar | `2`, depois `150,00` | Saque recusado por saldo insuficiente | R$ 125,00 |

Após essas operações, selecione `4` para consultar o extrato.

```text
========== EXTRATO BANCÁRIO ==========

DEPÓSITO    + R$ 200,00
SAQUE       - R$ 75,00

-------------------------------------
Saldo atual: R$ 125,00
=====================================
```

O extrato contém apenas as duas operações aprovadas. Digite `0` para encerrar.

## Regras de negócio

- Toda conta começa com saldo de R$ 0,00.
- Depósitos e saques exigem um valor positivo com até duas casas decimais significativas. A conta recusa valores que exigiriam arredondamento.
- Um saque pode ser igual ao saldo disponível. Um saque acima do saldo é recusado.
- Operações recusadas preservam o saldo e o extrato. Operações aprovadas aparecem no extrato em ordem de realização.
- O terminal aceita valores simples como `200`, `200,00`, `200.00` e `75,50`. Formatos com separador de milhares ou ambíguos, como `1.000,00` e `1.000`, são recusados. Para depositar mil reais, digite `1000` ou `1000,00`.

## Estrutura do projeto

```text
simulador-conta-bancaria-java/
├── src/
│   ├── main/java/br/com/portfolio/banco/
│   │   ├── Main.java
│   │   ├── ContaBancaria.java
│   │   ├── Movimentacao.java
│   │   └── TipoMovimentacao.java
│   └── test/java/br/com/portfolio/banco/
│       └── ContaBancariaTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Conceitos praticados

- **Controle de fluxo e métodos.** `Main` usa `Scanner`, repetição, decisões e tratamento de exceções para ler opções e apresentar resultados.
- **Classes, objetos, construtores e encapsulamento.** `ContaBancaria` inicializa e protege o saldo. `Movimentacao` guarda o tipo e o valor definidos no construtor.
- **Valores monetários.** `BigDecimal` representa decimais exatamente quando criado a partir de texto. `compareTo` compara o valor numérico, inclusive quando as quantidades de casas decimais são diferentes.
- **Enumerações e listas.** O `enum TipoMovimentacao` limita os tipos a `DEPOSITO` e `SAQUE`. Um `ArrayList` mantém os registros na ordem em que foram adicionados.
- **Testes unitários.** JUnit 5 verifica o comportamento de `ContaBancaria`. Os testes seguem Arrange, Act, Assert ao preparar os dados, executar a ação e conferir o resultado.
- **Versionamento e documentação.** Git acompanha as mudanças, o GitHub hospeda o repositório e o README em Markdown explica como reproduzir o projeto.

## Limitações da versão atual

O simulador mantém uma conta por execução. O saldo e o extrato são armazenados em memória e descartados ao encerrar. O uso é local pelo terminal, sem cadastro ou autenticação.

## Possíveis melhorias

- Adicionar uma segunda conta e transferências, registrando a saída na origem e a entrada no destino.
- Incluir data e hora nas movimentações.
- Salvar o saldo e o extrato em arquivo para restaurá-los na próxima execução.
