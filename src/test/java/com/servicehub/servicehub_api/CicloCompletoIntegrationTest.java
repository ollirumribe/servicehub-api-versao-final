package com.servicehub.servicehub_api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Repete os 15 passos da bancada de testes do professor (frontend/app.js),
 * para conferir o contrato sem precisar do Docker nem do navegador.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CicloCompletoIntegrationTest {

    private static final String SENHA = "Senha123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void cicloCompletoDaBancada() throws Exception {
        String sufixo = String.valueOf(System.nanoTime());
        String emailPrestador = "prestador." + sufixo + "@bancada.servicehub";
        String emailCliente = "cliente." + sufixo + "@bancada.servicehub";

        // 1. API no ar
        mockMvc.perform(get("/api/v1/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));

        // 2 e 3. Cadastro de prestador e cliente: 201, com id, sem senha
        JsonNode prestador = json(enviar(post("/api/v1/auth/register"), null, Map.of(
                "fullName", "Joao Prestador", "email", emailPrestador, "password", SENHA, "role", "PROVIDER"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("PROVIDER"))
                .andExpect(content().string(not(containsString("password")))));
        long prestadorId = prestador.get("id").asLong();

        enviar(post("/api/v1/auth/register"), null, Map.of(
                "fullName", "Maria Cliente", "email", emailCliente, "password", SENHA, "role", "CLIENT"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());

        // 4 e 5. Login: 200 com accessToken
        String tokenPrestador = login(emailPrestador);
        String tokenCliente = login(emailCliente);

        // 6. Prestador publica serviço: providerId vem do token
        JsonNode servico = json(enviar(post("/api/v1/services"), tokenPrestador, Map.of(
                "title", "Instalacao eletrica residencial", "description", "Tomadas, disjuntores e fiacao",
                "price", 150.0, "category", "ELETRICA"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.providerId").value(prestadorId)));
        long servicoId = servico.get("id").asLong();

        // 7. Cliente contrata: PENDING e totalPrice copiado do serviço
        JsonNode ordem = json(enviar(post("/api/v1/service-requests"), tokenCliente, Map.of(
                "serviceId", servicoId,
                "scheduledAt", LocalDateTime.now().plusDays(7).withNano(0).toString(),
                "notes", "Apartamento 302"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalPrice").value(150.0)));
        long ordemId = ordem.get("id").asLong();

        // 8, 9 e 10. Prestador aceita, inicia e conclui
        for (String novoStatus : new String[]{"ACCEPTED", "IN_PROGRESS", "COMPLETED"}) {
            enviar(patch("/api/v1/service-requests/" + ordemId + "/status"), tokenPrestador,
                    Map.of("status", novoStatus))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(novoStatus));
        }

        // 11. Cliente avalia
        enviar(post("/api/v1/service-requests/" + ordemId + "/reviews"), tokenCliente,
                Map.of("rating", 5, "comment", "Pontual e caprichoso."))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        // 12. Avaliações do serviço (público, página com "content")
        mockMvc.perform(get("/api/v1/services/" + servicoId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].rating").value(5));

        // 13. Sem token: 401 em ProblemDetail
        enviar(post("/api/v1/services"), null, Map.of("title", "Teste", "price", 10, "category", "OUTROS"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Content-Type", containsString("application/problem+json")))
                .andExpect(jsonPath("$.type", endsWith("unauthorized")));

        // 14. Cliente publicando serviço: 403 em ProblemDetail
        enviar(post("/api/v1/services"), tokenCliente, Map.of("title", "Teste", "price", 10, "category", "OUTROS"))
                .andExpect(status().isForbidden())
                .andExpect(header().string("Content-Type", containsString("application/problem+json")))
                .andExpect(jsonPath("$.type", endsWith("forbidden")));

        // 15. Ordem concluída voltando a PENDING: 409 em ProblemDetail
        enviar(patch("/api/v1/service-requests/" + ordemId + "/status"), tokenPrestador,
                Map.of("status", "PENDING"))
                .andExpect(status().isConflict())
                .andExpect(header().string("Content-Type", containsString("application/problem+json")))
                .andExpect(jsonPath("$.type", endsWith("invalid-transition")));
    }

    @Test
    void naoPodeAvaliarOrdemNaoConcluida() throws Exception {
        String sufixo = String.valueOf(System.nanoTime());
        String emailPrestador = "p." + sufixo + "@teste.servicehub";
        String emailCliente = "c." + sufixo + "@teste.servicehub";
        enviar(post("/api/v1/auth/register"), null, Map.of(
                "fullName", "Prestador", "email", emailPrestador, "password", SENHA, "role", "PROVIDER"));
        enviar(post("/api/v1/auth/register"), null, Map.of(
                "fullName", "Cliente", "email", emailCliente, "password", SENHA, "role", "CLIENT"));
        String tokenPrestador = login(emailPrestador);
        String tokenCliente = login(emailCliente);

        long servicoId = json(enviar(post("/api/v1/services"), tokenPrestador, Map.of(
                "title", "Pintura", "price", 80, "category", "PINTURA"))).get("id").asLong();
        long ordemId = json(enviar(post("/api/v1/service-requests"), tokenCliente, Map.of(
                "serviceId", servicoId,
                "scheduledAt", LocalDateTime.now().plusDays(3).withNano(0).toString()))).get("id").asLong();

        // A ordem ainda está PENDING: avaliar viola a regra -> 409
        enviar(post("/api/v1/service-requests/" + ordemId + "/reviews"), tokenCliente, Map.of("rating", 4))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type", endsWith("business-rule")));
    }

    // ---------- auxiliares ----------

    private String login(String email) throws Exception {
        return json(enviar(post("/api/v1/auth/login"), null, Map.of("email", email, "password", SENHA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists()))
                .get("accessToken").asText();
    }

    private ResultActions enviar(MockHttpServletRequestBuilder req, String token, Object corpo) throws Exception {
        req.contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(corpo));
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }
        return mockMvc.perform(req);
    }

    private JsonNode json(ResultActions resultado) throws Exception {
        return objectMapper.readTree(resultado.andReturn().getResponse().getContentAsString());
    }
}
