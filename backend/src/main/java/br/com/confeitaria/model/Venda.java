package br.com.confeitaria.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @NotNull(message = "O sabor do produto é obrigatório")
    private SaborProduto saborProduto;

    @ManyToOne
    @NotNull(message = "O cliente é obrigatório")
    private Cliente cliente;

    @NotNull(message = "A quantidade é obrigatória")
    @DecimalMin(value = "1", message = "A quantidade deve ser maior que zero")
    private Integer quantidade;

    private BigDecimal desconto;

    private String status;

    private String formaPagamento;

    private LocalDateTime dataVenda;

    // Custo de produção "congelado" no momento da venda (rendimento da Receita do sabor vendido).
    // Assim, mudar o preço de um ingrediente depois não altera o lucro de vendas já feitas.
    private BigDecimal custoProducao;

    @OneToMany(
            mappedBy = "venda",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    @JsonIgnore
    private List<Pagamento> pagamentos = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SaborProduto getSaborProduto() {
        return saborProduto;
    }

    public void setSaborProduto(SaborProduto saborProduto) {
        this.saborProduto = saborProduto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        this.desconto = desconto;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public LocalDateTime getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDateTime dataVenda) {
        this.dataVenda = dataVenda;
    }

    public List<Pagamento> getPagamentos() {
        return pagamentos;
    }

    public void setPagamentos(List<Pagamento> pagamentos) {
        this.pagamentos = pagamentos;
    }

    public BigDecimal getCustoProducao() {
        return custoProducao;
    }

    public void setCustoProducao(BigDecimal custoProducao) {
        this.custoProducao = custoProducao;
    }

    @JsonProperty("valorUnitario")
    public BigDecimal calcularValorUnitario() {

        if (saborProduto == null ||
                saborProduto.getPrecoVenda() == null) {

            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return saborProduto.getPrecoVenda()
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("valorTotal")
    public BigDecimal calcularValorTotal() {

        if (quantidade == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return calcularValorUnitario()
                .multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("valorFinal")
    public BigDecimal calcularValorFinal() {

        BigDecimal descontoFinal =
                desconto == null ? BigDecimal.ZERO : desconto;

        return calcularValorTotal()
                .subtract(descontoFinal)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("valorPago")
    public BigDecimal calcularValorPago() {

        if (pagamentos == null || pagamentos.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return pagamentos.stream()
                .map(Pagamento::getValor)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("aReceber")
    public BigDecimal calcularAReceber() {

        BigDecimal valorAReceber =
                calcularValorFinal()
                        .subtract(calcularValorPago());

        if (valorAReceber.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return valorAReceber.setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("lucroBruto")
    public BigDecimal calcularLucroBruto() {

        if (custoProducao == null) {
            return null;
        }

        return calcularValorFinal()
                .subtract(custoProducao)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @JsonProperty("caxinha")
    public BigDecimal calcularCaxinha() {

        BigDecimal caxinha =
                calcularValorPago()
                        .subtract(calcularValorFinal());

        if (caxinha.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return caxinha.setScale(2, RoundingMode.HALF_UP);
    }
}