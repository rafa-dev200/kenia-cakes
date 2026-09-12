package br.com.confeitaria.service;

import br.com.confeitaria.model.Cliente;
import br.com.confeitaria.model.Receita;
import br.com.confeitaria.model.SaborProduto;
import br.com.confeitaria.model.Venda;
import br.com.confeitaria.repository.ClienteRepository;
import br.com.confeitaria.repository.ReceitaRepository;
import br.com.confeitaria.repository.SaborProdutoRepository;
import br.com.confeitaria.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final SaborProdutoRepository saborProdutoRepository;
    private final ClienteRepository clienteRepository;
    private final ReceitaRepository receitaRepository;

    public VendaService(
            VendaRepository vendaRepository,
            SaborProdutoRepository saborProdutoRepository,
            ClienteRepository clienteRepository,
            ReceitaRepository receitaRepository
    ) {
        this.vendaRepository = vendaRepository;
        this.saborProdutoRepository = saborProdutoRepository;
        this.clienteRepository = clienteRepository;
        this.receitaRepository = receitaRepository;
    }

    // Busca a Receita (ficha técnica) ligada ao sabor vendido e "congela" o custo
    // de produção daquele momento em custoProducao, multiplicado pela quantidade vendida.
    // Se o sabor ainda não tem receita cadastrada, o custo fica null (não dá pra calcular lucro).
    private BigDecimal calcularCustoProducao(
            SaborProduto saborProduto,
            Integer quantidade
    ) {
        Receita receita = receitaRepository
                .findBySabor_Id(saborProduto.getId())
                .orElse(null);

        if (receita == null || quantidade == null) {
            return null;
        }

        return receita.calcularCustoPorUnidade()
                .multiply(BigDecimal.valueOf(quantidade));
    }

    public Venda salvar(Venda venda) {

        Long saborProdutoId = venda.getSaborProduto().getId();
        Long clienteId = venda.getCliente().getId();

        SaborProduto saborProduto = saborProdutoRepository
                .findById(saborProdutoId)
                .orElse(null);

        Cliente cliente = clienteRepository
                .findById(clienteId)
                .orElse(null);

        if (saborProduto == null || cliente == null) {
            return null;
        }

        venda.setSaborProduto(saborProduto);
        venda.setCliente(cliente);
        venda.setDataVenda(LocalDateTime.now());
        venda.setCustoProducao(
                calcularCustoProducao(saborProduto, venda.getQuantidade())
        );

        if (venda.getStatus() == null || venda.getStatus().isBlank()) {
            venda.setStatus("PENDENTE");
        }

        return vendaRepository.save(venda);
    }

    public List<Venda> listarTodos() {
        return vendaRepository.findAll();
    }

    public Venda buscarPorId(Long id) {
        return vendaRepository.findById(id).orElse(null);
    }

    public Venda atualizar(Long id, Venda vendaAtualizada) {

        Venda venda = buscarPorId(id);

        if (venda == null) {
            return null;
        }

        Long saborProdutoId = vendaAtualizada
                .getSaborProduto()
                .getId();

        Long clienteId = vendaAtualizada
                .getCliente()
                .getId();

        SaborProduto saborProduto = saborProdutoRepository
                .findById(saborProdutoId)
                .orElse(null);

        Cliente cliente = clienteRepository
                .findById(clienteId)
                .orElse(null);

        if (saborProduto == null || cliente == null) {
            return null;
        }

        venda.setSaborProduto(saborProduto);
        venda.setCliente(cliente);
        venda.setQuantidade(vendaAtualizada.getQuantidade());
        venda.setDesconto(vendaAtualizada.getDesconto());
        venda.setStatus(vendaAtualizada.getStatus());
        venda.setFormaPagamento(vendaAtualizada.getFormaPagamento());
        venda.setCustoProducao(
                calcularCustoProducao(saborProduto, venda.getQuantidade())
        );

        if (venda.getDataVenda() == null) {
            venda.setDataVenda(LocalDateTime.now());
        }

        return vendaRepository.save(venda);
    }

    public void excluir(Long id) {
        vendaRepository.deleteById(id);
    }

    public List<Venda> listarPorCliente(Long clienteId) {
        return vendaRepository.findByClienteId(clienteId);
    }

    public List<Venda> listarPorPeriodo(
            LocalDate inicio,
            LocalDate fim
    ) {
        LocalDateTime dataInicio =
                inicio.atStartOfDay();

        LocalDateTime dataFim =
                fim.atTime(LocalTime.MAX);

        return vendaRepository.findByDataVendaBetween(
                dataInicio,
                dataFim
        );
    }

    public List<Venda> listarPorClienteEPeriodo(
            Long clienteId,
            LocalDate inicio,
            LocalDate fim
    ) {
        LocalDateTime dataInicio =
                inicio.atStartOfDay();

        LocalDateTime dataFim =
                fim.atTime(LocalTime.MAX);

        return vendaRepository.findByClienteIdAndDataVendaBetween(
                clienteId,
                dataInicio,
                dataFim
        );
    }

    public BigDecimal calcularTotal(List<Venda> vendas) {

        return vendas.stream()
                .map(Venda::calcularValorFinal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularTotalDoDia(LocalDate data) {

        List<Venda> vendas = listarPorPeriodo(data, data);

        return calcularTotal(vendas);
    }

    public BigDecimal calcularTotalDoMes(
            int ano,
            int mes
    ) {

        LocalDate inicio =
                LocalDate.of(ano, mes, 1);

        LocalDate fim =
                inicio.withDayOfMonth(
                        inicio.lengthOfMonth()
                );

        return calcularTotal(
                listarPorPeriodo(inicio, fim)
        );
    }

    public BigDecimal calcularTotalDoAno(int ano) {

        LocalDate inicio =
                LocalDate.of(ano, 1, 1);

        LocalDate fim =
                LocalDate.of(ano, 12, 31);

        return calcularTotal(
                listarPorPeriodo(inicio, fim)
        );
    }
}