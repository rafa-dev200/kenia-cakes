package br.com.confeitaria.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
public class ItemReceita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore
    @NotNull(message = "A receita é obrigatória")
    private Receita receita;

    @ManyToOne
    @NotNull(message = "O ingrediente é obrigatório")
    private Ingrediente ingrediente;

    @NotNull(message = "A quantidade usada é obrigatória")
    @DecimalMin(value = "0.01", message = "A quantidade deve ser maior que zero")
    private Double quantidadeUsada;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Receita getReceita() {
        return receita;
    }

    public void setReceita(Receita receita) {
        this.receita = receita;
    }

    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.ingrediente = ingrediente;
    }

    public Double getQuantidadeUsada() {
        return quantidadeUsada;
    }

    public void setQuantidadeUsada(Double quantidadeUsada) {
        this.quantidadeUsada = quantidadeUsada;
    }

    @JsonProperty("custo")
    public BigDecimal calcularCusto() {

        if (ingrediente == null ||
                ingrediente.getPrecoEmbalagem() == null ||
                ingrediente.getQuantidadeEmbalagem() == null ||
                quantidadeUsada == null ||
                ingrediente.getQuantidadeEmbalagem() == 0) {

            return BigDecimal.ZERO;
        }

        BigDecimal quantidadeEmbalagem =
                BigDecimal.valueOf(ingrediente.getQuantidadeEmbalagem());

        BigDecimal quantidadeUsadaBigDecimal =
                BigDecimal.valueOf(quantidadeUsada);

        BigDecimal precoPorUnidade =
                ingrediente.getPrecoEmbalagem()
                        .divide(
                                quantidadeEmbalagem,
                                6,
                                RoundingMode.HALF_UP
                        );

        return precoPorUnidade
                .multiply(quantidadeUsadaBigDecimal)
                .setScale(2, RoundingMode.HALF_UP);
    }
}