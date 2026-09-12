package br.com.confeitaria.controller;

import br.com.confeitaria.model.Receita;
import br.com.confeitaria.service.ReceitaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/receitas")
@CrossOrigin(origins = "http://localhost:5173")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @PostMapping
    public ResponseEntity<Receita> salvar(
            @Valid @RequestBody Receita receita
    ) {
        Receita receitaSalva = receitaService.salvar(receita);
        return ResponseEntity.ok(receitaSalva);
    }

    @GetMapping
    public ResponseEntity<List<Receita>> listarTodos() {
        List<Receita> receitas = receitaService.listarTodos();
        return ResponseEntity.ok(receitas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Receita> buscarPorId(@PathVariable Long id) {
        Receita receita = receitaService.buscarPorId(id);

        if (receita == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(receita);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Receita> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Receita receita
    ) {
        Receita receitaAtualizada =
                receitaService.atualizar(id, receita);

        if (receitaAtualizada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(receitaAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        receitaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}