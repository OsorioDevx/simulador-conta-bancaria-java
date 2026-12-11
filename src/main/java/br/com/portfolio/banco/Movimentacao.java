package br.com.portfolio.banco;

import java.math.BigDecimal;

public final class Movimentacao {
    private final TipoMovimentacao tipo;
    private final BigDecimal valor;

    public Movimentacao(TipoMovimentacao tipo, BigDecimal valor) {
        this.tipo = tipo;
        this.valor = valor;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }
}
