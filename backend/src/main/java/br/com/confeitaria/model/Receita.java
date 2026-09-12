package br.com.confeitaria.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Receita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome da receita é obrigatório")
    private String nome;

    private Integer rendimento;

    private BigDecimal margemLucro;

    private BigDecimal precoVenda;

    @ManyToOne
    private SaborProduto sabor;

    @OneToMany(mappedBy = "receita", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemReceita> itens = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getRendimento() {
        return rendimento;
    }

    public void setRendimento(Integer rendimento) {
        this.rendimento = rendimento;
    }

    public BigDecimal getMargemLucro() {
        return margemLucro;
    }

    public void setMargemLucro(BigDecimal margemLucro) {
        this.margemLucro = margemLucro;
    }

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }

    public List<ItemReceita> getItens() {
        return itens;
    }

    public void setItens(List<ItemReceita> itens) {
        this.itens = itens;
    }

    public SaborProduto getSabor() {
        return sabor;
    }

    public void setSabor(SaborProduto sabor) {
        this.sabor = sabor;
    }

    @JsonProperty("custoTotal")
    public BigDecimal calcularCustoTotal() {

        BigDecimal custoTotal = BigDecimal.ZERO;

        for (ItemReceita item : itens) {
            custoTotal = custoTotal.add(item.calcularCusto());
        }

        return custoTotal.setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("custoPorUnidade")
    public BigDecimal calcularCustoPorUnidade() {

        if (rendimento == null || rendimento <= 0) {
            return BigDecimal.ZERO;
        }

        return calcularCustoTotal()
                .divide(
                        BigDecimal.valueOf(rendimento),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    @JsonProperty("precoSugerido")
    public BigDecimal calcularPrecoSugerido() {

        if (margemLucro == null) {
            return calcularCustoPorUnidade();
        }

        BigDecimal porcentagemLucro =
                margemLucro.divide(
                        BigDecimal.valueOf(100),
                        4,
                        RoundingMode.HALF_UP
                );

        return calcularCustoPorUnidade()
                .multiply(
                        BigDecimal.ONE.add(porcentagemLucro)
                )
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("lucroPorUnidade")
    public BigDecimal calcularLucroPorUnidade() {

        if (precoVenda == null) {
            return BigDecimal.ZERO;
        }

        return precoVenda
                .subtract(calcularCustoPorUnidade())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("lucroTotal")
    public BigDecimal calcularLucroTotal() {

        if (rendimento == null || rendimento <= 0 || precoVenda == null) {
            return BigDecimal.ZERO;
        }

        return calcularLucroPorUnidade()
                .multiply(BigDecimal.valueOf(rendimento))
                .setScale(2, RoundingMode.HALF_UP);
    }
}