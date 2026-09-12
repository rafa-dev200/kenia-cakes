package br.com.confeitaria.controller;

import br.com.confeitaria.service.RelatorioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/relatorios")
@CrossOrigin(origins = "http://localhost:5173")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/clientes")
    public ResponseEntity<List<Map<String, Object>>> gastosPorCliente() {
        return ResponseEntity.ok(
                relatorioService.gastosPorCliente()
        );
    }

    @GetMapping("/cliente-que-mais-compra")
    public ResponseEntity<Map<String, Object>> clienteQueMaisCompra() {
        return ResponseEntity.ok(
                relatorioService.clienteQueMaisCompra()
        );
    }

    @GetMapping("/produtos")
    public ResponseEntity<List<Map<String, Object>>> vendasPorProduto() {
        return ResponseEntity.ok(
                relatorioService.vendasPorProduto()
        );
    }

    @GetMapping("/produto-mais-vendido")
    public ResponseEntity<Map<String, Object>> produtoMaisVendido() {
        return ResponseEntity.ok(
                relatorioService.produtoMaisVendido()
        );
    }

    @GetMapping("/sabores")
    public ResponseEntity<List<Map<String, Object>>> vendasPorSabor() {
        return ResponseEntity.ok(
                relatorioService.vendasPorSabor()
        );
    }

    @GetMapping("/sabor-mais-vendido")
    public ResponseEntity<Map<String, Object>> saborMaisVendido() {
        return ResponseEntity.ok(
                relatorioService.saborMaisVendido()
        );
    }

    @GetMapping("/periodo")
    public ResponseEntity<Map<String, Object>> resumoPorPeriodo(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim
    ) {
        return ResponseEntity.ok(
                relatorioService.resumoPorPeriodo(
                        inicio,
                        fim
                )
        );
    }
}