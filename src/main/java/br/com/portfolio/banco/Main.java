package br.com.portfolio.banco;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final NumberFormat FORMATO_MONETARIO =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    public static void main(String[] args) {
        ContaBancaria conta = new ContaBancaria();
        try (Scanner scanner = new Scanner(System.in)) {
            executarMenu(scanner, conta);
        }
        System.out.println("Até logo!");
    }

    private static void executarMenu(Scanner scanner, ContaBancaria conta) {
        while (true) {
            System.out.print("""

                    ================================
                         SIMULADOR CONTA BANCÁRIA
                    ================================

                    1 - Depositar
                    2 - Sacar
                    3 - Consultar saldo
                    4 - Consultar extrato
                    0 - Sair

                    Escolha uma opção:
                    """);

            if (!scanner.hasNextLine()) {
                return;
            }

            String opcao = scanner.nextLine().trim();
            switch (opcao) {
                case "1", "2" -> {
                    TipoMovimentacao tipo = opcao.equals("1")
                            ? TipoMovimentacao.DEPOSITO : TipoMovimentacao.SAQUE;
                    System.out.println(tipo == TipoMovimentacao.DEPOSITO
                            ? "Informe o valor do depósito:" : "Informe o valor do saque:");

                    if (!scanner.hasNextLine()) {
                        return;
                    }
                    realizarOperacao(conta, tipo, scanner.nextLine().trim());
                }
                case "3" -> System.out.println("Saldo disponível: " + formatarMoeda(conta.getSaldo()));
                case "4" -> exibirExtrato(conta);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opção inválida. Escolha uma opção do menu.");
            }
        }
    }

    private static void realizarOperacao(ContaBancaria conta, TipoMovimentacao tipo, String entrada) {
        try {
            BigDecimal valor = interpretarValor(entrada);
            if (tipo == TipoMovimentacao.DEPOSITO) {
                conta.depositar(valor);
                System.out.println("Depósito realizado com sucesso.");
            } else {
                conta.sacar(valor);
                System.out.println("Saque realizado com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            System.out.println("Operação recusada. " + erro.getMessage());
        }
    }

    private static BigDecimal interpretarValor(String entrada) {
        if (!entrada.matches("-?[0-9]+([,.][0-9]+)?")) {
            throw new IllegalArgumentException("Informe um valor como 200 ou 75,50, sem separador de milhares.");
        }

        // Um único grupo de três dígitos pode ser confundido com um separador de milhares.
        if (entrada.matches("-?[1-9][0-9]{0,2}[,.][0-9]{3}")) {
            throw new IllegalArgumentException("Valor ambíguo. Digite 1000 ou 1,00, conforme o valor desejado.");
        }

        return new BigDecimal(entrada.replace(',', '.'));
    }

    private static void exibirExtrato(ContaBancaria conta) {
        System.out.println("========== EXTRATO BANCÁRIO ==========");
        System.out.println();
        List<Movimentacao> extrato = conta.getExtrato();
        if (extrato.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada.");
        }

        for (Movimentacao movimentacao : extrato) {
            boolean deposito = movimentacao.getTipo() == TipoMovimentacao.DEPOSITO;
            String tipo = deposito ? "DEPÓSITO" : "SAQUE";
            String sinal = deposito ? "+" : "-";
            System.out.printf("%-11s %s %s%n", tipo, sinal, formatarMoeda(movimentacao.getValor()));
        }

        System.out.println();
        System.out.println("-------------------------------------");
        System.out.println("Saldo atual: " + formatarMoeda(conta.getSaldo()));
        System.out.println("=====================================");
    }

    private static String formatarMoeda(BigDecimal valor) {
        return FORMATO_MONETARIO.format(valor).replace('\u00a0', ' ');
    }
}
