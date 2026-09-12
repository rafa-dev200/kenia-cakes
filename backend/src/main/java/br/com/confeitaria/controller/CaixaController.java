package br.com.confeitaria.controller;

import br.com.confeitaria.model.Caixa;
import br.com.confeitaria.service.CaixaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/caixa")
@CrossOrigin(origins = "http://localhost:5173")
public class CaixaController {

    private final CaixaService caixaService;

    public CaixaController(CaixaService caixaService) {
        this.caixaService = caixaService;
    }

    @PostMapping
    public ResponseEntity<Caixa> salvar(
            @Valid @RequestBody Caixa caixa
    ) {
        Caixa caixaSalvo = caixaService.salvar(caixa);

        return ResponseEntity.ok(caixaSalvo);
    }

    @GetMapping
    public ResponseEntity<List<Caixa>> listarTodos() {
        List<Caixa> movimentacoes = caixaService.listarTodos();

        return ResponseEntity.ok(movimentacoes);
    }

    @GetMapping("/resumo")
    public ResponseEntity<Map<String, Object>> resumo() {
        return ResponseEntity.ok(caixaService.calcularResumo());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Caixa> buscarPorId(@PathVariable Long id) {
        Caixa caixa = caixaService.buscarPorId(id);

        if (caixa == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(caixa);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Caixa> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Caixa caixa
    ) {
        Caixa caixaAtualizado =
                caixaService.atualizar(id, caixa);

        if (caixaAtualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(caixaAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        caixaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}