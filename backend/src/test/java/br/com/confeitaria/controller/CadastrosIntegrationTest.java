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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Testes de integração dos cadastros: criar, listar, buscar, editar e excluir
// produtos, sabores, ingredientes, receitas, itens de receita, vendas, pagamentos e caixa.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CadastrosIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String token;

    @BeforeEach
    void fazerLogin() throws Exception {
        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"usuario-teste\",\"senha\":\"senha-teste\"}"))
                .andReturn().getResponse().getContentAsString();

        token = JsonPath.read(resposta, "$.token");
    }

    @Test
    void produtoESabor() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Bolo\"}");
        enviar(put("/produtos/" + produtoId), "{\"nome\":\"Bolo caseiro\"}")
                .andExpect(jsonPath("$.nome").value("Bolo caseiro"));
        buscar("/produtos/" + produtoId).andExpect(jsonPath("$.nome").value("Bolo caseiro"));
        buscar("/produtos").andExpect(jsonPath("$", hasSize(1)));

        long saborId = criar("/sabores",
                "{\"nome\":\"Cenoura\",\"precoVenda\":50.00,\"produto\":{\"id\":" + produtoId + "}}");
        enviar(put("/sabores/" + saborId),
                "{\"nome\":\"Cenoura com chocolate\",\"precoVenda\":55.00,\"produto\":{\"id\":" + produtoId + "}}")
                .andExpect(jsonPath("$.precoVenda").value(55.00));
        buscar("/sabores/" + saborId).andExpect(jsonPath("$.nome").value("Cenoura com chocolate"));
        buscar("/sabores").andExpect(jsonPath("$", hasSize(1)));

        // sabor de um produto que não existe
        enviar(post("/sabores"), "{\"nome\":\"X\",\"precoVenda\":1.00,\"produto\":{\"id\":9999}}")
                .andExpect(status().isNotFound());

        excluir("/sabores/" + saborId);
        buscar("/sabores/" + saborId).andExpect(status().isNotFound());
        excluir("/produtos/" + produtoId);
        buscar("/produtos/" + produtoId).andExpect(status().isNotFound());
    }

    @Test
    void ingredienteReceitaEItens() throws Exception {
        long farinhaId = criar("/ingredientes",
                "{\"nome\":\"Farinha\",\"quantidadeEmbalagem\":1000,\"unidade\":\"g\",\"precoEmbalagem\":6.00}");
        enviar(put("/ingredientes/" + farinhaId),
                "{\"nome\":\"Farinha de trigo\",\"quantidadeEmbalagem\":1000,\"unidade\":\"g\",\"precoEmbalagem\":8.00}")
                .andExpect(jsonPath("$.precoEmbalagem").value(8.00));
        buscar("/ingredientes/" + farinhaId).andExpect(jsonPath("$.nome").value("Farinha de trigo"));
        buscar("/ingredientes").andExpect(jsonPath("$", hasSize(1)));

        // Os itens são salvos junto com a receita, como a tela de Receitas faz.
        // 500 g de farinha a R$ 8,00 o quilo = R$ 4,00
        long receitaId = criar("/receitas", "{\"nome\":\"Massa básica\",\"rendimento\":4,"
                + "\"itens\":[{\"ingrediente\":{\"id\":" + farinhaId + "},\"quantidadeUsada\":500}]}");

        String itens = buscar("/itens-receita")
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString();
        long itemId = ((Number) JsonPath.read(itens, "$[0].id")).longValue();
        buscar("/itens-receita/" + itemId).andExpect(jsonPath("$.custo").value(4.00));

        enviar(put("/receitas/" + receitaId), "{\"nome\":\"Massa de bolo\",\"rendimento\":8,\"margemLucro\":50,"
                + "\"itens\":[{\"ingrediente\":{\"id\":" + farinhaId + "},\"quantidadeUsada\":1000}]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Massa de bolo"));
        buscar("/receitas/" + receitaId)
                .andExpect(jsonPath("$.custoTotal").value(8.00))
                .andExpect(jsonPath("$.custoPorUnidade").value(1.00))
                .andExpect(jsonPath("$.precoSugerido").value(1.50));
        buscar("/receitas").andExpect(jsonPath("$", hasSize(1)));

        excluir("/receitas/" + receitaId);
        buscar("/receitas/" + receitaId).andExpect(status().isNotFound());
        excluir("/ingredientes/" + farinhaId);
        buscar("/ingredientes/" + farinhaId).andExpect(status().isNotFound());
    }

    @Test
    void editarEExcluirVendaEPagamento() throws Exception {
        long produtoId = criar("/produtos", "{\"nome\":\"Cookie\"}");
        long saborId = criar("/sabores",
                "{\"nome\":\"Red velvet\",\"precoVenda\":7.00,\"produto\":{\"id\":" + produtoId + "}}");
        long clienteId = criar("/clientes", "{\"nome\":\"Cliente Teste\"}");

        long vendaId = criar("/vendas", "{\"saborProduto\":{\"id\":" + saborId + "},"
                + "\"cliente\":{\"id\":" + clienteId + "},\"quantidade\":2}");

        enviar(put("/vendas/" + vendaId), "{\"saborProduto\":{\"id\":" + saborId + "},"
                + "\"cliente\":{\"id\":" + clienteId + "},\"quantidade\":4,\"desconto\":3.00,"
                + "\"status\":\"PENDENTE\",\"formaPagamento\":\"DINHEIRO\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorFinal").value(25.00));
        buscar("/vendas").andExpect(jsonPath("$", hasSize(1)));

        String hoje = LocalDate.now().toString();
        buscar("/vendas/periodo?inicio=" + hoje + "&fim=" + hoje).andExpect(jsonPath("$", hasSize(1)));
        buscar("/vendas/filtro?clienteId=" + clienteId + "&inicio=" + hoje + "&fim=" + hoje)
                .andExpect(jsonPath("$", hasSize(1)));
        buscar("/vendas/total/mes?ano=" + LocalDate.now().getYear() + "&mes=" + LocalDate.now().getMonthValue())
                .andExpect(jsonPath("$.totalVendido").value(25.00));
        buscar("/vendas/total/ano?ano=" + LocalDate.now().getYear())
                .andExpect(jsonPath("$.totalVendido").value(25.00));

        long pagamentoId = criar("/pagamentos",
                "{\"venda\":{\"id\":" + vendaId + "},\"valor\":10.00,\"formaPagamento\":\"DINHEIRO\"}");
        buscar("/pagamentos/" + pagamentoId).andExpect(jsonPath("$.valor").value(10.00));
        buscar("/pagamentos").andExpect(jsonPath("$", hasSize(1)));
        buscar("/vendas/" + vendaId).andExpect(jsonPath("$.status").value("PARCIAL"));

        // excluir o pagamento volta a venda para pendente
        excluir("/pagamentos/" + pagamentoId);
        buscar("/vendas/" + vendaId).andExpect(jsonPath("$.status").value("PENDENTE"));

        // pagamento para venda que não existe
        enviar(post("/pagamentos"), "{\"venda\":{\"id\":9999},\"valor\":10.00,\"formaPagamento\":\"PIX\"}")
                .andExpect(status().isNotFound());

        buscar("/relatorios/clientes").andExpect(jsonPath("$", hasSize(1)));
        buscar("/relatorios/produtos").andExpect(jsonPath("$", hasSize(1)));
        buscar("/relatorios/sabores").andExpect(jsonPath("$", hasSize(1)));

        excluir("/vendas/" + vendaId);
        buscar("/vendas/" + vendaId).andExpect(status().isNotFound());
    }

    @Test
    void movimentacoesDoCaixa() throws Exception {
        long despesaId = criar("/caixa",
                "{\"valor\":35.00,\"tipo\":\"DESPESA\",\"descricao\":\"Compra de embalagens\"}");
        enviar(put("/caixa/" + despesaId),
                "{\"valor\":40.00,\"tipo\":\"DESPESA\",\"descricao\":\"Compra de embalagens e fitas\"}")
                .andExpect(jsonPath("$.valor").value(40.00));
        buscar("/caixa/" + despesaId).andExpect(jsonPath("$.descricao").value("Compra de embalagens e fitas"));
        buscar("/caixa/resumo").andExpect(jsonPath("$.despesas").value(40.00));

        excluir("/caixa/" + despesaId);
        buscar("/caixa/" + despesaId).andExpect(status().isNotFound());
    }

    @Test
    void registrosQueNaoExistemDevolvem404() throws Exception {
        for (String rota : new String[]{"/produtos/9999", "/sabores/9999", "/ingredientes/9999",
                "/receitas/9999", "/itens-receita/9999", "/vendas/9999", "/pagamentos/9999",
                "/caixa/9999", "/clientes/9999"}) {
            buscar(rota).andExpect(status().isNotFound());
        }

        enviar(put("/produtos/9999"), "{\"nome\":\"X\"}").andExpect(status().isNotFound());
        enviar(put("/clientes/9999"), "{\"nome\":\"X\"}").andExpect(status().isNotFound());
        enviar(put("/receitas/9999"), "{\"nome\":\"X\",\"itens\":[]}").andExpect(status().isNotFound());
        enviar(put("/caixa/9999"), "{\"valor\":1.00,\"tipo\":\"DESPESA\"}").andExpect(status().isNotFound());
        enviar(put("/ingredientes/9999"),
                "{\"nome\":\"X\",\"quantidadeEmbalagem\":1,\"unidade\":\"g\",\"precoEmbalagem\":1.00}")
                .andExpect(status().isNotFound());
    }

    private long criar(String rota, String json) throws Exception {
        String resposta = enviar(post(rota), json)
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();

        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private ResultActions buscar(String rota) throws Exception {
        return mockMvc.perform(comToken(get(rota)));
    }

    private void excluir(String rota) throws Exception {
        mockMvc.perform(comToken(delete(rota))).andExpect(status().is2xxSuccessful());
    }

    private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String json) throws Exception {
        return mockMvc.perform(comToken(requisicao).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private MockHttpServletRequestBuilder comToken(MockHttpServletRequestBuilder requisicao) {
        return requisicao.header("Authorization", "Bearer " + token);
    }
}
