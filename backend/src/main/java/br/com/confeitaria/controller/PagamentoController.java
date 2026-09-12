package br.com.confeitaria.controller;

import br.com.confeitaria.model.Pagamento;
import br.com.confeitaria.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pagamentos")
@CrossOrigin(origins = "http://localhost:5173")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    public ResponseEntity<Pagamento> salvar(
            @Valid @RequestBody Pagamento pagamento
    ) {
        Pagamento pagamentoSalvo = pagamentoService.salvar(pagamento);

        if (pagamentoSalvo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(pagamentoSalvo);
    }

    @GetMapping
    public ResponseEntity<List<Pagamento>> listarTodos() {
        List<Pagamento> pagamentos = pagamentoService.listarTodos();

        return ResponseEntity.ok(pagamentos);
    }

    @GetMapping("/venda/{vendaId}")
    public ResponseEntity<List<Pagamento>> listarPorVenda(
            @PathVariable Long vendaId
    ) {
        List<Pagamento> pagamentos =
                pagamentoService.listarPorVenda(vendaId);

        return ResponseEntity.ok(pagamentos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pagamento> buscarPorId(@PathVariable Long id) {
        Pagamento pagamento = pagamentoService.buscarPorId(id);

        if (pagamento == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(pagamento);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pagamentoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}