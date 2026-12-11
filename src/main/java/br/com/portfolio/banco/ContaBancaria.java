package br.com.portfolio.banco;

import java.math.BigDecimal;

public class ContaBancaria {
    private BigDecimal saldo;

    public ContaBancaria() {
        saldo = new BigDecimal("0.00");
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void depositar(BigDecimal valor) {
        BigDecimal valorMonetario = normalizarValor(valor);
        saldo = saldo.add(valorMonetario);
    }

    public void sacar(BigDecimal valor) {
        BigDecimal valorMonetario = normalizarValor(valor);
        if (valorMonetario.compareTo(saldo) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente para o saque.");
        }

        saldo = saldo.subtract(valorMonetario);
    }

    private BigDecimal normalizarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Informe um valor maior que zero.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O valor deve ter no máximo duas casas decimais significativas.");
        }

        return valor.setScale(2);
    }
}
