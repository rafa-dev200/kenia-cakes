package br.com.confeitaria.service;

import br.com.confeitaria.model.Caixa;
import br.com.confeitaria.model.Pagamento;
import br.com.confeitaria.model.Venda;
import br.com.confeitaria.repository.CaixaRepository;
import br.com.confeitaria.repository.PagamentoRepository;
import br.com.confeitaria.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final VendaRepository vendaRepository;
    private final PagamentoRepository pagamentoRepository;

    public CaixaService(
            CaixaRepository caixaRepository,
            VendaRepository vendaRepository,
            PagamentoRepository pagamentoRepository
    ) {
        this.caixaRepository = caixaRepository;
        this.vendaRepository = vendaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    public Caixa salvar(Caixa caixa) {

        caixa.setDataMovimentacao(LocalDateTime.now());

        return caixaRepository.save(caixa);
    }

    public List<Caixa> listarTodos() {
        return caixaRepository.findAll();
    }

    public Caixa buscarPorId(Long id) {
        return caixaRepository.findById(id).orElse(null);
    }

    public Caixa atualizar(Long id, Caixa caixaAtualizado) {

        Caixa caixa = buscarPorId(id);

        if (caixa == null) {
            return null;
        }

        caixa.setValor(caixaAtualizado.getValor());
        caixa.setTipo(caixaAtualizado.getTipo());
        caixa.setDescricao(caixaAtualizado.getDescricao());
        caixa.setFormaPagamento(caixaAtualizado.getFormaPagamento());

        return caixaRepository.save(caixa);
    }

    public void excluir(Long id) {
        caixaRepository.deleteById(id);
    }

    public Map<String, Object> calcularResumo() {

        List<Caixa> movimentacoes = caixaRepository.findAll();
        List<Venda> vendas = vendaRepository.findAll();
        List<Pagamento> pagamentos = pagamentoRepository.findAll();

        BigDecimal recebido = pagamentos.stream()
                .map(Pagamento::getValor)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalVendido = vendas.stream()
                .map(Venda::calcularValorFinal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal despesas = movimentacoes.stream()
                .filter(movimentacao ->
                        "DESPESA".equalsIgnoreCase(movimentacao.getTipo()))
                .map(Caixa::getValor)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal sangrias = movimentacoes.stream()
                .filter(movimentacao ->
                        "SANGRIA".equalsIgnoreCase(movimentacao.getTipo()))
                .map(Caixa::getValor)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal caxinha = pagamentos.stream()
                .map(Pagamento::calcularCaxinha)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPagoConsiderado = pagamentos.stream()
                .map(pagamento -> {

                    if (pagamento.getVenda() == null ||
                            pagamento.getValor() == null) {
                        return BigDecimal.ZERO;
                    }

                    BigDecimal valorFinal =
                            pagamento.getVenda().calcularValorFinal();

                    return pagamento.getValor().min(valorFinal);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal aReceber = totalVendido.subtract(totalPagoConsiderado);

        if (aReceber.compareTo(BigDecimal.ZERO) < 0) {
            aReceber = BigDecimal.ZERO;
        }

        BigDecimal saldoAtual = recebido
                .subtract(despesas)
                .subtract(sangrias);

        BigDecimal saldoSeTodosPagarem = totalVendido
                .add(caxinha)
                .subtract(despesas)
                .subtract(sangrias);

        long quantidadeVendas = vendas.size();

        long vendasPagas = vendas.stream()
                .filter(venda ->
                        "PAGO".equalsIgnoreCase(venda.getStatus()))
                .count();

        long vendasPendentes = vendas.stream()
                .filter(venda ->
                        "PENDENTE".equalsIgnoreCase(venda.getStatus()))
                .count();

        long vendasParciais = vendas.stream()
                .filter(venda ->
                        "PARCIAL".equalsIgnoreCase(venda.getStatus()))
                .count();

        Map<String, Object> resumo = new HashMap<>();

        resumo.put("totalVendido", arredondar(totalVendido));
        resumo.put("recebido", arredondar(recebido));
        resumo.put("caxinha", arredondar(caxinha));
        resumo.put("aReceber", arredondar(aReceber));
        resumo.put("despesas", arredondar(despesas));
        resumo.put("sangrias", arredondar(sangrias));
        resumo.put("saldoAtual", arredondar(saldoAtual));
        resumo.put("saldoSeTodosPagarem", arredondar(saldoSeTodosPagarem));

        resumo.put("quantidadeVendas", quantidadeVendas);
        resumo.put("vendasPagas", vendasPagas);
        resumo.put("vendasPendentes", vendasPendentes);
        resumo.put("vendasParciais", vendasParciais);

        return resumo;
    }

    private BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}