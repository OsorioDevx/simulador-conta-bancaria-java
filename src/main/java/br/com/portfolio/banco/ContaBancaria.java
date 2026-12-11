package br.com.portfolio.banco;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ContaBancaria {
    private BigDecimal saldo;
    private final ArrayList<Movimentacao> movimentacoes = new ArrayList<>();

    public ContaBancaria() {
        saldo = new BigDecimal("0.00");
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public List<Movimentacao> getExtrato() {
        return List.copyOf(movimentacoes);
    }

    public void depositar(BigDecimal valor) {
        BigDecimal valorMonetario = normalizarValor(valor);
        saldo = saldo.add(valorMonetario);
        movimentacoes.add(new Movimentacao(TipoMovimentacao.DEPOSITO, valorMonetario));
    }

    public void sacar(BigDecimal valor) {
        BigDecimal valorMonetario = normalizarValor(valor);
        if (valorMonetario.compareTo(saldo) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente para o saque");
        }

        saldo = saldo.subtract(valorMonetario);
        movimentacoes.add(new Movimentacao(TipoMovimentacao.SAQUE, valorMonetario));
    }

    private BigDecimal normalizarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Informe um valor maior que zero");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O valor deve ter no máximo duas casas decimais");
        }

        return valor.setScale(2);
    }
}
