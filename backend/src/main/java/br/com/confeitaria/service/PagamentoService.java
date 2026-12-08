package br.com.confeitaria.service;

import br.com.confeitaria.model.Caixa;
import br.com.confeitaria.model.Pagamento;
import br.com.confeitaria.model.Venda;
import br.com.confeitaria.repository.CaixaRepository;
import br.com.confeitaria.repository.PagamentoRepository;
import br.com.confeitaria.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final VendaRepository vendaRepository;
    private final CaixaRepository caixaRepository;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            VendaRepository vendaRepository,
            CaixaRepository caixaRepository
    ) {
        this.pagamentoRepository = pagamentoRepository;
        this.vendaRepository = vendaRepository;
        this.caixaRepository = caixaRepository;
    }

    public Pagamento salvar(Pagamento pagamento) {

        Long vendaId = pagamento.getVenda().getId();

        Venda venda = vendaRepository
                .findById(vendaId)
                .orElse(null);

        if (venda == null) {
            return null;
        }

        pagamento.setVenda(venda);
        pagamento.setDataPagamento(LocalDateTime.now());

        Pagamento pagamentoSalvo =
                pagamentoRepository.save(pagamento);

        atualizarStatusVenda(venda);

        registrarEntradaNoCaixa(pagamentoSalvo, venda);

        return pagamentoSalvo;
    }

    public List<Pagamento> listarTodos() {
        return pagamentoRepository.findAll();
    }

    public Pagamento buscarPorId(Long id) {
        return pagamentoRepository.findById(id).orElse(null);
    }

    public List<Pagamento> listarPorVenda(Long vendaId) {
        return pagamentoRepository.findByVendaId(vendaId);
    }

    public void excluir(Long id) {

        Pagamento pagamento = buscarPorId(id);

        if (pagamento == null) {
            return;
        }

        Venda venda = pagamento.getVenda();

        // Estorna do caixa a entrada gerada por este pagamento,
        // para o saldo não continuar contando um dinheiro que foi desfeito
        removerEntradaDoCaixa(pagamento, venda);

        pagamentoRepository.deleteById(id);

        atualizarStatusVenda(venda);
    }

    private void removerEntradaDoCaixa(Pagamento pagamento, Venda venda) {

        caixaRepository.findByDescricao(descricaoNoCaixa(venda)).stream()
                .filter(caixa -> "ENTRADA".equals(caixa.getTipo()))
                .filter(caixa -> caixa.getValor() != null
                        && caixa.getValor().compareTo(pagamento.getValor()) == 0)
                .findFirst()
                .ifPresent(caixaRepository::delete);
    }

    static String descricaoNoCaixa(Venda venda) {
        return "Pagamento da venda #" + venda.getId();
    }

    private void atualizarStatusVenda(Venda venda) {

        List<Pagamento> pagamentos =
                pagamentoRepository.findByVendaId(venda.getId());

        BigDecimal totalPago = pagamentos.stream()
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valorFinal = venda.calcularValorFinal();

        if (totalPago.compareTo(BigDecimal.ZERO) == 0) {

            venda.setStatus("PENDENTE");

        } else if (totalPago.compareTo(valorFinal) < 0) {

            venda.setStatus("PARCIAL");

        } else {

            venda.setStatus("PAGO");
        }

        vendaRepository.save(venda);
    }

    private void registrarEntradaNoCaixa(
            Pagamento pagamento,
            Venda venda
    ) {

        Caixa caixa = new Caixa();

        caixa.setValor(pagamento.getValor());
        caixa.setTipo("ENTRADA");
        caixa.setDescricao(descricaoNoCaixa(venda));
        caixa.setFormaPagamento(pagamento.getFormaPagamento());
        caixa.setDataMovimentacao(pagamento.getDataPagamento());

        caixaRepository.save(caixa);
    }
}