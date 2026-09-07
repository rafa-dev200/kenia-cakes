package br.com.confeitaria.service;

import br.com.confeitaria.model.Cliente;
import br.com.confeitaria.model.SaborProduto;
import br.com.confeitaria.model.Venda;
import br.com.confeitaria.repository.ClienteRepository;
import br.com.confeitaria.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RelatorioService {

    private final VendaRepository vendaRepository;
    private final ClienteRepository clienteRepository;

    public RelatorioService(
            VendaRepository vendaRepository,
            ClienteRepository clienteRepository
    ) {
        this.vendaRepository = vendaRepository;
        this.clienteRepository = clienteRepository;
    }

    public List<Map<String, Object>> gastosPorCliente() {

        List<Cliente> clientes = clienteRepository.findAll();
        List<Venda> vendas = vendaRepository.findAll();

        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Cliente cliente : clientes) {

            List<Venda> vendasCliente = vendas.stream()
                    .filter(venda ->
                            venda.getCliente() != null &&
                                    venda.getCliente().getId().equals(cliente.getId())
                    )
                    .toList();

            BigDecimal totalGasto = vendasCliente.stream()
                    .map(Venda::calcularValorFinal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long quantidadeCompras = vendasCliente.size();

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("clienteId", cliente.getId());
            item.put("cliente", cliente.getNome());
            item.put("quantidadeCompras", quantidadeCompras);
            item.put("totalGasto", arredondar(totalGasto));

            resultado.add(item);
        }

        resultado.sort(
                Comparator.comparing(
                        (Map<String, Object> item) ->
                                (BigDecimal) item.get("totalGasto")
                ).reversed()
        );

        return resultado;
    }

    public Map<String, Object> clienteQueMaisCompra() {

        List<Map<String, Object>> clientes =
                gastosPorCliente();

        if (clientes.isEmpty()) {
            return Map.of();
        }

        return clientes.get(0);
    }

    public List<Map<String, Object>> vendasPorProduto() {

        List<Venda> vendas = vendaRepository.findAll();

        Map<Long, Map<String, Object>> agrupado = new HashMap<>();

        for (Venda venda : vendas) {

            if (venda.getSaborProduto() == null ||
                    venda.getSaborProduto().getProduto() == null) {
                continue;
            }

            Long produtoId =
                    venda.getSaborProduto()
                            .getProduto()
                            .getId();

            String nomeProduto =
                    venda.getSaborProduto()
                            .getProduto()
                            .getNome();

            Map<String, Object> item =
                    agrupado.computeIfAbsent(
                            produtoId,
                            id -> {

                                Map<String, Object> novo =
                                        new LinkedHashMap<>();

                                novo.put("produtoId", id);
                                novo.put("produto", nomeProduto);
                                novo.put("quantidadeVendida", 0);

                                return novo;
                            }
                    );

            int quantidadeAtual =
                    (Integer) item.get("quantidadeVendida");

            item.put(
                    "quantidadeVendida",
                    quantidadeAtual + venda.getQuantidade()
            );
        }

        List<Map<String, Object>> resultado =
                new ArrayList<>(agrupado.values());

        resultado.sort(
                Comparator.comparing(
                        (Map<String, Object> item) ->
                                (Integer) item.get("quantidadeVendida")
                ).reversed()
        );

        return resultado;
    }

    public Map<String, Object> produtoMaisVendido() {

        List<Map<String, Object>> produtos =
                vendasPorProduto();

        if (produtos.isEmpty()) {
            return Map.of();
        }

        return produtos.get(0);
    }

    public List<Map<String, Object>> vendasPorSabor() {

        List<Venda> vendas = vendaRepository.findAll();

        Map<Long, Map<String, Object>> agrupado = new HashMap<>();

        for (Venda venda : vendas) {

            SaborProduto sabor = venda.getSaborProduto();

            if (sabor == null) {
                continue;
            }

            Long saborId = sabor.getId();

            Map<String, Object> item =
                    agrupado.computeIfAbsent(
                            saborId,
                            id -> {

                                Map<String, Object> novo =
                                        new LinkedHashMap<>();

                                novo.put("saborId", id);
                                novo.put("sabor", sabor.getNome());

                                novo.put(
                                        "produto",
                                        sabor.getProduto() != null
                                                ? sabor.getProduto().getNome()
                                                : null
                                );

                                novo.put("quantidadeVendida", 0);

                                return novo;
                            }
                    );

            int quantidadeAtual =
                    (Integer) item.get("quantidadeVendida");

            item.put(
                    "quantidadeVendida",
                    quantidadeAtual + venda.getQuantidade()
            );
        }

        List<Map<String, Object>> resultado =
                new ArrayList<>(agrupado.values());

        resultado.sort(
                Comparator.comparing(
                        (Map<String, Object> item) ->
                                (Integer) item.get("quantidadeVendida")
                ).reversed()
        );

        return resultado;
    }

    public Map<String, Object> saborMaisVendido() {

        List<Map<String, Object>> sabores =
                vendasPorSabor();

        if (sabores.isEmpty()) {
            return Map.of();
        }

        return sabores.get(0);
    }

    public Map<String, Object> resumoPorPeriodo(
            LocalDate inicio,
            LocalDate fim
    ) {

        List<Venda> vendas = vendaRepository.findByDataVendaBetween(
                inicio.atStartOfDay(),
                fim.atTime(23, 59, 59, 999_999_999)
        );

        BigDecimal totalVendido = vendas.stream()
                .map(Venda::calcularValorFinal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int quantidadeVendida = vendas.stream()
                .mapToInt(Venda::getQuantidade)
                .sum();

        Map<String, Object> resultado =
                new LinkedHashMap<>();

        resultado.put("inicio", inicio);
        resultado.put("fim", fim);
        resultado.put("quantidadeVendas", vendas.size());
        resultado.put(
                "quantidadeItensVendidos",
                quantidadeVendida
        );
        resultado.put(
                "totalVendido",
                arredondar(totalVendido)
        );

        return resultado;
    }

    private BigDecimal arredondar(BigDecimal valor) {

        return valor.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }
}