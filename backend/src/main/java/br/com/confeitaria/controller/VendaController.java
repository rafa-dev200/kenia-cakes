package br.com.confeitaria.controller;

import br.com.confeitaria.model.Venda;
import br.com.confeitaria.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/vendas")
@CrossOrigin(origins = "http://localhost:5173")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    public ResponseEntity<Venda> salvar(
            @Valid @RequestBody Venda venda
    ) {
        Venda vendaSalva = vendaService.salvar(venda);

        if (vendaSalva == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(vendaSalva);
    }

    @GetMapping
    public ResponseEntity<List<Venda>> listarTodos() {
        List<Venda> vendas = vendaService.listarTodos();

        return ResponseEntity.ok(vendas);
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Venda>> listarPorCliente(
            @PathVariable Long clienteId
    ) {
        return ResponseEntity.ok(
                vendaService.listarPorCliente(clienteId)
        );
    }

    @GetMapping("/periodo")
    public ResponseEntity<List<Venda>> listarPorPeriodo(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim
    ) {
        return ResponseEntity.ok(
                vendaService.listarPorPeriodo(inicio, fim)
        );
    }

    @GetMapping("/filtro")
    public ResponseEntity<List<Venda>> listarPorClienteEPeriodo(
            @RequestParam Long clienteId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim
    ) {
        return ResponseEntity.ok(
                vendaService.listarPorClienteEPeriodo(
                        clienteId,
                        inicio,
                        fim
                )
        );
    }

    @GetMapping("/total/dia")
    public ResponseEntity<Map<String, Object>> totalDoDia(
            @RequestParam LocalDate data
    ) {
        BigDecimal total =
                vendaService.calcularTotalDoDia(data);

        return ResponseEntity.ok(
                Map.of(
                        "data", data,
                        "totalVendido", total
                )
        );
    }

    @GetMapping("/total/mes")
    public ResponseEntity<Map<String, Object>> totalDoMes(
            @RequestParam int ano,
            @RequestParam int mes
    ) {
        BigDecimal total =
                vendaService.calcularTotalDoMes(ano, mes);

        return ResponseEntity.ok(
                Map.of(
                        "ano", ano,
                        "mes", mes,
                        "totalVendido", total
                )
        );
    }

    @GetMapping("/total/ano")
    public ResponseEntity<Map<String, Object>> totalDoAno(
            @RequestParam int ano
    ) {
        BigDecimal total =
                vendaService.calcularTotalDoAno(ano);

        return ResponseEntity.ok(
                Map.of(
                        "ano", ano,
                        "totalVendido", total
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venda> buscarPorId(
            @PathVariable Long id
    ) {
        Venda venda = vendaService.buscarPorId(id);

        if (venda == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(venda);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Venda> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Venda venda
    ) {
        Venda vendaAtualizada =
                vendaService.atualizar(id, venda);

        if (vendaAtualizada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(vendaAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id
    ) {
        vendaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}