package br.com.confeitaria.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Testes unitários do cálculo de custo e preço da receita (RF02),
// que era a maior dificuldade da confeitaria antes do sistema.
class ReceitaTest {

    @Test
    void custoDoItemEhProporcionalAQuantidadeUsada() {
        // leite condensado: caixa de 395 g por R$ 7,90 = R$ 0,02 por grama
        ItemReceita item = item(ingrediente("7.90", 395.0), 790.0);

        assertEquals(new BigDecimal("15.80"), item.calcularCusto());
    }

    @Test
    void itemSemIngredienteOuComEmbalagemZeradaCustaZero() {
        assertEquals(BigDecimal.ZERO, item(null, 100.0).calcularCusto());
        assertEquals(BigDecimal.ZERO, item(ingrediente("10.00", 0.0), 100.0).calcularCusto());
        assertEquals(BigDecimal.ZERO, item(ingrediente("10.00", 500.0), null).calcularCusto());
    }

    @Test
    void custoTotalSomaTodosOsItens() {
        Receita receita = receitaDeBoloDePote();

        // 15,80 (leite condensado) + 8,00 (chocolate)
        assertEquals(new BigDecimal("23.80"), receita.calcularCustoTotal());
    }

    @Test
    void custoPorUnidadeDivideOCustoPeloRendimento() {
        Receita receita = receitaDeBoloDePote();

        assertEquals(new BigDecimal("2.38"), receita.calcularCustoPorUnidade());
    }

    @Test
    void precoSugeridoAplicaAMargemDeLucro() {
        Receita receita = receitaDeBoloDePote();
        receita.setMargemLucro(new BigDecimal("100"));

        // custo de 2,38 com 100% de margem
        assertEquals(new BigDecimal("4.76"), receita.calcularPrecoSugerido());
    }

    @Test
    void semMargemOPrecoSugeridoEhOProprioCusto() {
        Receita receita = receitaDeBoloDePote();

        assertEquals(new BigDecimal("2.38"), receita.calcularPrecoSugerido());
    }

    @Test
    void lucroUsaOPrecoDeVendaInformado() {
        Receita receita = receitaDeBoloDePote();
        receita.setPrecoVenda(new BigDecimal("12.00"));

        assertEquals(new BigDecimal("9.62"), receita.calcularLucroPorUnidade());
        assertEquals(new BigDecimal("96.20"), receita.calcularLucroTotal());
    }

    @Test
    void rendimentoZeradoNaoCausaDivisaoPorZero() {
        Receita receita = receitaDeBoloDePote();
        receita.setRendimento(0);
        receita.setPrecoVenda(new BigDecimal("12.00"));

        assertEquals(BigDecimal.ZERO, receita.calcularCustoPorUnidade());
        assertEquals(BigDecimal.ZERO, receita.calcularLucroTotal());
    }

    @Test
    void semPrecoDeVendaOLucroFicaZerado() {
        Receita receita = receitaDeBoloDePote();

        assertEquals(BigDecimal.ZERO, receita.calcularLucroPorUnidade());
        assertEquals(BigDecimal.ZERO, receita.calcularLucroTotal());
    }

    private Receita receitaDeBoloDePote() {
        Receita receita = new Receita();
        receita.setNome("Bolo de pote de chocolate");
        receita.setRendimento(10);
        receita.getItens().add(item(ingrediente("7.90", 395.0), 790.0));
        receita.getItens().add(item(ingrediente("40.00", 1000.0), 200.0));
        return receita;
    }

    private Ingrediente ingrediente(String preco, Double quantidadeEmbalagem) {
        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setPrecoEmbalagem(new BigDecimal(preco));
        ingrediente.setQuantidadeEmbalagem(quantidadeEmbalagem);
        return ingrediente;
    }

    private ItemReceita item(Ingrediente ingrediente, Double quantidadeUsada) {
        ItemReceita item = new ItemReceita();
        item.setIngrediente(ingrediente);
        item.setQuantidadeUsada(quantidadeUsada);
        return item;
    }
}
