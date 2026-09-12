package br.com.confeitaria.controller;

import br.com.confeitaria.model.SaborProduto;
import br.com.confeitaria.service.SaborProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sabores")
@CrossOrigin(origins = "http://localhost:5173")
public class SaborProdutoController {

    private final SaborProdutoService saborProdutoService;

    public SaborProdutoController(
            SaborProdutoService saborProdutoService
    ) {
        this.saborProdutoService = saborProdutoService;
    }

    @PostMapping
    public ResponseEntity<SaborProduto> salvar(
            @Valid @RequestBody SaborProduto saborProduto
    ) {
        SaborProduto saborSalvo =
                saborProdutoService.salvar(saborProduto);

        if (saborSalvo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(saborSalvo);
    }

    @GetMapping
    public ResponseEntity<List<SaborProduto>> listarTodos() {
        List<SaborProduto> sabores =
                saborProdutoService.listarTodos();

        return ResponseEntity.ok(sabores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaborProduto> buscarPorId(
            @PathVariable Long id
    ) {
        SaborProduto sabor =
                saborProdutoService.buscarPorId(id);

        if (sabor == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(sabor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SaborProduto> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody SaborProduto saborProduto
    ) {
        SaborProduto saborAtualizado =
                saborProdutoService.atualizar(
                        id,
                        saborProduto
                );

        if (saborAtualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(saborAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id
    ) {
        saborProdutoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}