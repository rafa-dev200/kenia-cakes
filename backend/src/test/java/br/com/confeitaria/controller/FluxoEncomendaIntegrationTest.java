package br.com.confeitaria.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de integração do fluxo principal do sistema, passando por controller,
// service, repository e banco (H2 em memória):
// cadastra ingredientes e receita, registra uma encomenda, lança o sinal e o restante
// e confere custo, lucro, status do pagamento, caixa e relatórios.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FluxoEncomendaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String token;

    @BeforeEach
    void fazerLogin() throws Exception {
        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"usuario-teste\",\"senha\":\"senha-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        token = JsonPath.read(resposta, "$.token");
    }

    @Test
    void encomendaComSinalEPagamentoFinal() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Bolo de pote\"}");
        long saborId = criar("/sabores",
                "{\"nome\":\"Chocolate\",\"precoVenda\":12.00,\"produto\":{\"id\":" + produtoId + "}}");
        long leiteId = criar("/ingredientes",
                "{\"nome\":\"Leite condensado\",\"quantidadeEmbalagem\":395,\"unidade\":\"g\",\"precoEmbalagem\":7.90}");
        long chocolateId = criar("/ingredientes",
                "{\"nome\":\"Chocolate em pó\",\"quantidadeEmbalagem\":1000,\"unidade\":\"g\",\"precoEmbalagem\":40.00}");

        criar("/receitas", "{\"nome\":\"Bolo de pote chocolate\",\"rendimento\":10,\"margemLucro\":100,"
                + "\"sabor\":{\"id\":" + saborId + "},"
                + "\"itens\":[{\"ingrediente\":{\"id\":" + leiteId + "},\"quantidadeUsada\":790},"
                + "{\"ingrediente\":{\"id\":" + chocolateId + "},\"quantidadeUsada\":200}]}");

        long clienteId = criar("/clientes", "{\"nome\":\"Maria Teste\",\"telefone\":\"11999990000\"}");

        // Encomenda de 5 bolos de pote: 5 x 12,00 = 60,00. Custo: 5 x 2,38 = 11,90
        String venda = enviar(post("/vendas"), "{\"saborProduto\":{\"id\":" + saborId + "},"
                + "\"cliente\":{\"id\":" + clienteId + "},\"quantidade\":5,\"formaPagamento\":\"PIX\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.valorFinal").value(60.00))
                .andExpect(jsonPath("$.custoProducao").value(11.90))
                .andExpect(jsonPath("$.lucroBruto").value(48.10))
                .andReturn().getResponse().getContentAsString();
        long vendaId = ((Number) JsonPath.read(venda, "$.id")).longValue();

        // Sinal de 50%
        pagar(vendaId, "30.00");
        mockMvc.perform(comToken(get("/vendas/" + vendaId)))
                .andExpect(jsonPath("$.status").value("PARCIAL"))
                .andExpect(jsonPath("$.aReceber").value(30.00));

        // Restante na entrega
        pagar(vendaId, "30.00");
        mockMvc.perform(comToken(get("/vendas/" + vendaId)))
                .andExpect(jsonPath("$.status").value("PAGO"))
                .andExpect(jsonPath("$.aReceber").value(0.00));

        mockMvc.perform(comToken(get("/pagamentos/venda/" + vendaId)))
                .andExpect(jsonPath("$", hasSize(2)));

        // Cada pagamento vira uma entrada no caixa
        mockMvc.perform(comToken(get("/caixa")))
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(comToken(get("/caixa/resumo")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recebido").value(60.00))
                .andExpect(jsonPath("$.aReceber").value(0.00))
                .andExpect(jsonPath("$.vendasPagas").value(1));

        // Relatórios e totais
        mockMvc.perform(comToken(get("/relatorios/cliente-que-mais-compra")))
                .andExpect(jsonPath("$.cliente").value("Maria Teste"));
        mockMvc.perform(comToken(get("/relatorios/sabor-mais-vendido")))
                .andExpect(jsonPath("$.sabor").value("Chocolate"));
        mockMvc.perform(comToken(get("/relatorios/produto-mais-vendido")))
                .andExpect(status().isOk());
        mockMvc.perform(comToken(get("/relatorios/periodo")
                        .param("inicio", LocalDate.now().toString())
                        .param("fim", LocalDate.now().toString())))
                .andExpect(jsonPath("$.quantidadeVendas").value(1));
        mockMvc.perform(comToken(get("/vendas/total/dia").param("data", LocalDate.now().toString())))
                .andExpect(jsonPath("$.totalVendido").value(60.00));
        mockMvc.perform(comToken(get("/vendas/cliente/" + clienteId)))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    // Ajuste pedido pela Dandara na 2a rodada de validação:
    // excluir a venda (ou o pagamento) tem que tirar o dinheiro do caixa
    @Test
    void excluirVendaOuPagamentoRetiraODinheiroDoCaixa() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Bolo de pote\"}");
        long saborId = criar("/sabores",
                "{\"nome\":\"Maracujá\",\"precoVenda\":17.00,\"produto\":{\"id\":" + produtoId + "}}");
        long clienteId = criar("/clientes", "{\"nome\":\"Cliente Teste\"}");
        String vendaJson = "{\"saborProduto\":{\"id\":" + saborId + "},\"cliente\":{\"id\":" + clienteId
                + "},\"quantidade\":2}";

        // excluir só um pagamento estorna só aquela entrada
        long venda1 = criar("/vendas", vendaJson);
        pagar(venda1, "17.00");
        pagar(venda1, "17.00");
        String pagamentos = mockMvc.perform(comToken(get("/pagamentos/venda/" + venda1)))
                .andReturn().getResponse().getContentAsString();
        long pagamentoId = ((Number) JsonPath.read(pagamentos, "$[0].id")).longValue();
        mockMvc.perform(comToken(delete("/pagamentos/" + pagamentoId)))
                .andExpect(status().is2xxSuccessful());
        mockMvc.perform(comToken(get("/caixa"))).andExpect(jsonPath("$", hasSize(1)));

        // excluir a venda tira do caixa tudo o que ela tinha gerado
        mockMvc.perform(comToken(delete("/vendas/" + venda1)))
                .andExpect(status().is2xxSuccessful());
        mockMvc.perform(comToken(get("/caixa"))).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(comToken(get("/caixa/resumo")))
                .andExpect(jsonPath("$.recebido").value(0))
                .andExpect(jsonPath("$.saldoAtual").value(0));
    }

    @Test
    void vendaDeSaborSemReceitaFicaSemLucroCalculado() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Cookie\"}");
        long saborId = criar("/sabores",
                "{\"nome\":\"Gotas de chocolate\",\"precoVenda\":6.00,\"produto\":{\"id\":" + produtoId + "}}");
        long clienteId = criar("/clientes", "{\"nome\":\"João Teste\"}");

        enviar(post("/vendas"), "{\"saborProduto\":{\"id\":" + saborId + "},"
                + "\"cliente\":{\"id\":" + clienteId + "},\"quantidade\":3}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorFinal").value(18.00))
                .andExpect(jsonPath("$.lucroBruto").doesNotExist());
    }

    @Test
    void vendaComQuantidadeZeroEhRecusada() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Bolo\"}");
        long saborId = criar("/sabores",
                "{\"nome\":\"Ninho\",\"precoVenda\":80.00,\"produto\":{\"id\":" + produtoId + "}}");
        long clienteId = criar("/clientes", "{\"nome\":\"Ana Teste\"}");

        enviar(post("/vendas"), "{\"saborProduto\":{\"id\":" + saborId + "},"
                + "\"cliente\":{\"id\":" + clienteId + "},\"quantidade\":0}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void vendaParaClienteInexistenteDevolve404() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Bolo\"}");
        long saborId = criar("/sabores",
                "{\"nome\":\"Ninho\",\"precoVenda\":80.00,\"produto\":{\"id\":" + produtoId + "}}");

        enviar(post("/vendas"), "{\"saborProduto\":{\"id\":" + saborId + "},"
                + "\"cliente\":{\"id\":9999},\"quantidade\":1}")
                .andExpect(status().isNotFound());
    }

    @Test
    void cadastroDeClienteCompleto() throws Exception {
        long id = criar("/clientes", "{\"nome\":\"Cliente Teste\",\"telefone\":\"11911112222\"}");

        enviar(put("/clientes/" + id), "{\"nome\":\"Cliente Alterado\",\"telefone\":\"11933334444\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Cliente Alterado"));

        mockMvc.perform(comToken(get("/clientes")))
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(comToken(delete("/clientes/" + id)))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(comToken(get("/clientes/" + id)))
                .andExpect(status().isNotFound());
    }

    private long criar(String rota, String json) throws Exception {
        String resposta = enviar(post(rota), json)
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();

        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private void pagar(long vendaId, String valor) throws Exception {
        enviar(post("/pagamentos"), "{\"venda\":{\"id\":" + vendaId + "},\"valor\":" + valor
                + ",\"formaPagamento\":\"PIX\"}")
                .andExpect(status().isOk());
    }

    private ResultActions enviar(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder requisicao,
            String json
    ) throws Exception {
        return mockMvc.perform(comToken(requisicao)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder comToken(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder requisicao
    ) {
        return requisicao.header("Authorization", "Bearer " + token);
    }
}
