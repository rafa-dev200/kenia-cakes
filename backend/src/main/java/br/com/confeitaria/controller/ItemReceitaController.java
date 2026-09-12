package br.com.confeitaria.controller;

import br.com.confeitaria.model.ItemReceita;
import br.com.confeitaria.service.ItemReceitaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/itens-receita")
@CrossOrigin(origins = "http://localhost:5173")
public class ItemReceitaController {

    private final ItemReceitaService itemReceitaService;

    public ItemReceitaController(ItemReceitaService itemReceitaService) {
        this.itemReceitaService = itemReceitaService;
    }

    @PostMapping
    public ResponseEntity<ItemReceita> salvar(
            @Valid @RequestBody ItemReceita itemReceita
    ) {
        ItemReceita itemSalvo = itemReceitaService.salvar(itemReceita);

        return ResponseEntity.ok(itemSalvo);
    }

    @GetMapping
    public ResponseEntity<List<ItemReceita>> listarTodos() {
        List<ItemReceita> itens = itemReceitaService.listarTodos();

        return ResponseEntity.ok(itens);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemReceita> buscarPorId(@PathVariable Long id) {
        ItemReceita item = itemReceitaService.buscarPorId(id);

        if (item == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        itemReceitaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}