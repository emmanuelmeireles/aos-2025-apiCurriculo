package com.example.CurriculoApi;

import com.example.CurriculoApi.repository.CurriculoRepository;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CurriculoApiIntegrationTests {

    private static final String CURRICULOS_ENDPOINT = "/api/curriculos";

    @LocalServerPort
    private int port;

    @Autowired
    private CurriculoRepository repository;

    private final List<Long> createdCurriculoIds = new ArrayList<>();

    @AfterEach
    void cleanUpCreatedCurriculos() {
        repository.deleteAllById(createdCurriculoIds);
    }

    @Test
    @DisplayName("TC-API-001: cria currículo com todos os campos válidos")
    void createsCurriculoWithValidFields() {
        Map<String, String> payload = validCurriculo();

        Response response = given()
                .port(port)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(payload)
                .when()
                .post(CURRICULOS_ENDPOINT + "/create")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("nome", equalTo(payload.get("nome")))
                .body("email", equalTo(payload.get("email")))
                .body("telefone", equalTo(payload.get("telefone")))
                .extract()
                .response();

        createdCurriculoIds.add(response.jsonPath().getLong("id"));
    }

    @Test
    @DisplayName("TC-API-010: consulta currículo existente")
    void getsExistingCurriculo() {
        Map<String, String> payload = validCurriculo();
        Long id = createCurriculo(payload);

        given()
                .port(port)
                .when()
                .get(CURRICULOS_ENDPOINT + "/getCurriculo/{id}", id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id.intValue()))
                .body("nome", equalTo(payload.get("nome")))
                .body("email", equalTo(payload.get("email")));
    }

    @Test
    @DisplayName("TC-API-011: retorna 404 para currículo inexistente")
    void returnsNotFoundForMissingCurriculo() {
        given()
                .port(port)
                .when()
                .get(CURRICULOS_ENDPOINT + "/getCurriculo/{id}", Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("TC-API-012: rejeita ID não numérico")
    void rejectsNonNumericId() {
        given()
                .port(port)
                .when()
                .get(CURRICULOS_ENDPOINT + "/getCurriculo/abc")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("TC-API-016: responde no endpoint de saúde")
    void healthEndpointReturnsSuccessMessage() {
        given()
                .port(port)
                .when()
                .get(CURRICULOS_ENDPOINT + "/teste")
                .then()
                .statusCode(200)
                .body(equalTo("API funcionando!"));
    }

    @Test
    @DisplayName("TC-API-007: rejeita JSON malformado")
    void rejectsMalformedJson() {
        given()
                .port(port)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body("{\"nome\":")
                .when()
                .post(CURRICULOS_ENDPOINT + "/create")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("TC-API-003: rejeita currículo sem nome")
    void rejectsCurriculoWithoutName() {
        String payload = """
                {"email":"qa-%s@example.test","telefone":"11999990000"}
                """.formatted(UUID.randomUUID());

        assertInvalidCurriculo(payload);
    }

    @Test
    @DisplayName("TC-API-004: rejeita currículo sem e-mail")
    void rejectsCurriculoWithoutEmail() {
        assertInvalidCurriculo("""
                {"nome":"Pessoa QA","telefone":"11999990000"}
                """);
    }

    @Test
    @DisplayName("TC-API-005: rejeita objeto vazio")
    void rejectsEmptyCurriculo() {
        assertInvalidCurriculo("{}");
    }

    @Test
    @DisplayName("TC-API-006: rejeita campos obrigatórios nulos")
    void rejectsNullRequiredFields() {
        assertInvalidCurriculo("""
                {"nome":null,"email":null,"telefone":null}
                """);
    }

    @Test
    @DisplayName("TC-API-015: lista currículos cadastrados")
    void listsCreatedCurriculo() {
        Long id = createCurriculo(validCurriculo());

        Response response = given()
                .port(port)
                .when()
                .get(CURRICULOS_ENDPOINT + "/getTotal")
                .then()
                .statusCode(200)
                .extract()
                .response();

        List<Map<String, Object>> curriculos = response.jsonPath().getList("$");
        boolean containsCreatedCurriculo = curriculos.stream()
                .anyMatch(curriculo -> ((Number) curriculo.get("id")).longValue() == id);
        assertTrue(containsCreatedCurriculo, "A lista deve incluir o currículo criado pelo teste");
    }

    private void assertInvalidCurriculo(String payload) {
        long countBeforeRequest = repository.count();

        given()
                .port(port)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(payload)
                .when()
                .post(CURRICULOS_ENDPOINT + "/create")
                .then()
                .statusCode(400);

        assertEquals(countBeforeRequest, repository.count(),
                "Uma requisição inválida não deve persistir currículo");
    }

    private Long createCurriculo(Map<String, String> payload) {
        Long id = given()
                .port(port)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(payload)
                .when()
                .post(CURRICULOS_ENDPOINT + "/create")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("id");

        createdCurriculoIds.add(id);
        return id;
    }

    private Map<String, String> validCurriculo() {
        return Map.of(
                "nome", "Pessoa QA",
                "email", "qa-" + UUID.randomUUID() + "@example.test",
                "telefone", "11999990000"
        );
    }
}
