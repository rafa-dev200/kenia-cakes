package br.com.confeitaria.controller;

import br.com.confeitaria.model.Ingrediente;
import br.com.confeitaria.service.IngredienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ingredientes")
@CrossOrigin(origins = "http://localhost:5173")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    public IngredienteController(IngredienteService ingredienteService) {
        this.ingredienteService = ingredienteService;
    }

    @PostMapping
    public ResponseEntity<Ingrediente> salvar(
            @Valid @RequestBody Ingrediente ingrediente
    ) {
        Ingrediente ingredienteSalvo = ingredienteService.salvar(ingrediente);

        return ResponseEntity.ok(ingredienteSalvo);
    }

    @GetMapping
    public ResponseEntity<List<Ingrediente>> listarTodos() {
        List<Ingrediente> ingredientes = ingredienteService.listarTodos();

        return ResponseEntity.ok(ingredientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ingrediente> buscarPorId(@PathVariable Long id) {
        Ingrediente ingrediente = ingredienteService.buscarPorId(id);

        if (ingrediente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ingrediente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ingrediente> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Ingrediente ingrediente
    ) {
        Ingrediente ingredienteAtualizado =
                ingredienteService.atualizar(id, ingrediente);

        if (ingredienteAtualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ingredienteAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        ingredienteService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}