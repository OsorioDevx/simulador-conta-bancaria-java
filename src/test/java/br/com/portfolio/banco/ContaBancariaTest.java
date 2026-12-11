package br.com.portfolio.banco;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContaBancariaTest {

    @Test
    void novaContaComecaComSaldoZero() {
        ContaBancaria conta = new ContaBancaria();

        assertEquals(new BigDecimal("0.00"), conta.getSaldo());
    }

    @Test
    void novaContaComecaComExtratoVazio() {
        ContaBancaria conta = new ContaBancaria();

        assertTrue(conta.getExtrato().isEmpty());
    }

    @Test
    void depositoValidoAumentaSaldo() {
        ContaBancaria conta = contaComSaldo("10.00");

        conta.depositar(new BigDecimal("25.50"));

        assertEquals(new BigDecimal("35.50"), conta.getSaldo());
    }

    @Test
    void depositoValidoApareceNoExtrato() {
        ContaBancaria conta = new ContaBancaria();

        conta.depositar(new BigDecimal("40.25"));

        List<Movimentacao> extrato = conta.getExtrato();
        assertEquals(1, extrato.size());
        verificarMovimentacao(extrato.get(0), TipoMovimentacao.DEPOSITO, "40.25");
    }

    @Test
    void depositoNegativoEhRecusado() {
        ContaBancaria conta = new ContaBancaria();

        assertThrows(IllegalArgumentException.class, () -> conta.depositar(new BigDecimal("-1.00")));
    }

    @Test
    void depositoDeValorZeroEhRecusado() {
        ContaBancaria conta = new ContaBancaria();

        assertThrows(IllegalArgumentException.class, () -> conta.depositar(BigDecimal.ZERO));
    }

    @Test
    void saqueValidoDiminuiSaldo() {
        ContaBancaria conta = contaComSaldo("40.00");

        conta.sacar(new BigDecimal("15.50"));

        assertEquals(new BigDecimal("24.50"), conta.getSaldo());
    }

    @Test
    void saqueValidoApareceNoExtrato() {
        ContaBancaria conta = contaComSaldo("40.00");

        conta.sacar(new BigDecimal("15.50"));

        List<Movimentacao> extrato = conta.getExtrato();
        assertEquals(2, extrato.size());
        verificarMovimentacao(extrato.get(1), TipoMovimentacao.SAQUE, "15.50");
    }

    @Test
    void saqueAcimaDoSaldoEhRecusado() {
        ContaBancaria conta = contaComSaldo("40.00");

        assertThrows(IllegalArgumentException.class, () -> conta.sacar(new BigDecimal("40.01")));
    }

    @Test
    void saqueNegativoEhRecusado() {
        ContaBancaria conta = contaComSaldo("40.00");

        assertThrows(IllegalArgumentException.class, () -> conta.sacar(new BigDecimal("-1.00")));
    }

    @Test
    void saqueDeValorZeroEhRecusado() {
        ContaBancaria conta = contaComSaldo("40.00");

        assertThrows(IllegalArgumentException.class, () -> conta.sacar(BigDecimal.ZERO));
    }

    @Test
    void saqueIgualAoSaldoZeraConta() {
        ContaBancaria conta = contaComSaldo("40.00");

        conta.sacar(new BigDecimal("40"));

        assertEquals(new BigDecimal("0.00"), conta.getSaldo());
    }

    @Test
    void operacoesRecusadasPreservamSaldo() {
        ContaBancaria conta = contaComSaldo("40.00");

        assertThrows(IllegalArgumentException.class, () -> conta.depositar(new BigDecimal("-1.00")));
        assertEquals(new BigDecimal("40.00"), conta.getSaldo());

        assertThrows(IllegalArgumentException.class, () -> conta.sacar(new BigDecimal("40.01")));
        assertEquals(new BigDecimal("40.00"), conta.getSaldo());
    }

    @Test
    void operacoesRecusadasPreservamExtrato() {
        ContaBancaria conta = contaComSaldo("40.00");

        assertThrows(IllegalArgumentException.class, () -> conta.depositar(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> conta.sacar(new BigDecimal("40.01")));

        List<Movimentacao> extrato = conta.getExtrato();
        assertEquals(1, extrato.size());
        verificarMovimentacao(extrato.get(0), TipoMovimentacao.DEPOSITO, "40.00");
    }

    @Test
    void extratoMantemOrdemDasMovimentacoes() {
        ContaBancaria conta = new ContaBancaria();

        conta.depositar(new BigDecimal("40.00"));
        conta.sacar(new BigDecimal("15.00"));
        conta.depositar(new BigDecimal("10.00"));

        List<Movimentacao> extrato = conta.getExtrato();
        assertEquals(3, extrato.size());
        verificarMovimentacao(extrato.get(0), TipoMovimentacao.DEPOSITO, "40.00");
        verificarMovimentacao(extrato.get(1), TipoMovimentacao.SAQUE, "15.00");
        verificarMovimentacao(extrato.get(2), TipoMovimentacao.DEPOSITO, "10.00");
    }

    @Test
    void depositoComFracaoDeCentavoEhRecusado() {
        ContaBancaria conta = new ContaBancaria();

        assertThrows(IllegalArgumentException.class, () -> conta.depositar(new BigDecimal("10.501")));
    }

    @Test
    void saqueComFracaoDeCentavoEhRecusado() {
        ContaBancaria conta = contaComSaldo("40.00");

        assertThrows(IllegalArgumentException.class, () -> conta.sacar(new BigDecimal("10.501")));
    }

    @Test
    void zerosDecimaisFinaisSaoAceitosSemArredondamento() {
        ContaBancaria conta = contaComSaldo("20.00");

        conta.depositar(new BigDecimal("10.500"));
        conta.sacar(new BigDecimal("2.2500"));

        assertEquals(new BigDecimal("28.25"), conta.getSaldo());
        List<Movimentacao> extrato = conta.getExtrato();
        verificarMovimentacao(extrato.get(1), TipoMovimentacao.DEPOSITO, "10.50");
        verificarMovimentacao(extrato.get(2), TipoMovimentacao.SAQUE, "2.25");
    }

    @Test
    void extratoRetornadoNaoPermiteRemoverMovimentacoes() {
        ContaBancaria conta = contaComSaldo("40.00");
        List<Movimentacao> extrato = conta.getExtrato();

        assertThrows(UnsupportedOperationException.class, extrato::clear);

        assertEquals(1, conta.getExtrato().size());
    }

    @Test
    void cenarioPrincipalMantemSaldoDe125EApenasDuasMovimentacoes() {
        ContaBancaria conta = new ContaBancaria();

        conta.depositar(new BigDecimal("200.00"));
        conta.sacar(new BigDecimal("75.00"));
        assertThrows(IllegalArgumentException.class, () -> conta.sacar(new BigDecimal("150.00")));

        assertEquals(new BigDecimal("125.00"), conta.getSaldo());
        List<Movimentacao> extrato = conta.getExtrato();
        assertEquals(2, extrato.size());
        verificarMovimentacao(extrato.get(0), TipoMovimentacao.DEPOSITO, "200.00");
        verificarMovimentacao(extrato.get(1), TipoMovimentacao.SAQUE, "75.00");
    }

    private ContaBancaria contaComSaldo(String saldoInicial) {
        ContaBancaria conta = new ContaBancaria();
        conta.depositar(new BigDecimal(saldoInicial));
        return conta;
    }

    private void verificarMovimentacao(Movimentacao movimentacao, TipoMovimentacao tipo, String valor) {
        assertEquals(tipo, movimentacao.getTipo());
        assertEquals(new BigDecimal(valor), movimentacao.getValor());
    }
}
