package br.com.confeitaria.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Testes unitários dos valores da venda (RF03 e RF04):
// valor final com desconto, quanto já foi pago, quanto falta receber e o lucro bruto.
class VendaTest {

    @Test
    void valorTotalEhPrecoDoSaborVezesQuantidade() {
        Venda venda = venda("12.00", 5);

        assertEquals(new BigDecimal("12.00"), venda.calcularValorUnitario());
        assertEquals(new BigDecimal("60.00"), venda.calcularValorTotal());
    }

    @Test
    void valorFinalDescontaODesconto() {
        Venda venda = venda("12.00", 5);
        venda.setDesconto(new BigDecimal("10.00"));

        assertEquals(new BigDecimal("50.00"), venda.calcularValorFinal());
    }

    @Test
    void descontoMaiorQueOTotalNaoDeixaValorNegativo() {
        Venda venda = venda("12.00", 1);
        venda.setDesconto(new BigDecimal("50.00"));

        assertEquals(new BigDecimal("0.00"), venda.calcularValorFinal());
    }

    @Test
    void sinalDe50PorCentoDeixaMetadeAReceber() {
        Venda venda = venda("12.00", 10);
        pagar(venda, "60.00");

        assertEquals(new BigDecimal("60.00"), venda.calcularValorPago());
        assertEquals(new BigDecimal("60.00"), venda.calcularAReceber());
    }

    @Test
    void pagamentoCompletoZeraOValorAReceber() {
        Venda venda = venda("12.00", 10);
        pagar(venda, "60.00");
        pagar(venda, "60.00");

        assertEquals(new BigDecimal("0.00"), venda.calcularAReceber());
        assertEquals(new BigDecimal("0.00"), venda.calcularCaxinha());
    }

    @Test
    void pagamentoAMaisViraCaxinha() {
        Venda venda = venda("12.00", 10);
        pagar(venda, "125.00");

        assertEquals(new BigDecimal("0.00"), venda.calcularAReceber());
        assertEquals(new BigDecimal("5.00"), venda.calcularCaxinha());
    }

    @Test
    void lucroBrutoEhValorFinalMenosCustoDeProducao() {
        Venda venda = venda("12.00", 10);
        venda.setCustoProducao(new BigDecimal("23.80"));

        assertEquals(new BigDecimal("96.20"), venda.calcularLucroBruto());
    }

    @Test
    void semReceitaCadastradaOLucroFicaSemValor() {
        Venda venda = venda("12.00", 10);

        assertNull(venda.calcularLucroBruto());
    }

    @Test
    void vendaSemSaborOuQuantidadeNaoQuebraOsCalculos() {
        Venda venda = new Venda();

        assertEquals(new BigDecimal("0.00"), venda.calcularValorUnitario());
        assertEquals(new BigDecimal("0.00"), venda.calcularValorTotal());
        assertEquals(new BigDecimal("0.00"), venda.calcularValorPago());
        assertEquals(new BigDecimal("0.00"), venda.calcularAReceber());
    }

    private Venda venda(String precoSabor, int quantidade) {
        SaborProduto sabor = new SaborProduto();
        sabor.setNome("Bolo de pote chocolate");
        sabor.setPrecoVenda(new BigDecimal(precoSabor));

        Venda venda = new Venda();
        venda.setSaborProduto(sabor);
        venda.setQuantidade(quantidade);
        return venda;
    }

    private void pagar(Venda venda, String valor) {
        Pagamento pagamento = new Pagamento();
        pagamento.setValor(new BigDecimal(valor));
        pagamento.setVenda(venda);
        venda.getPagamentos().add(pagamento);
    }
}
