package com.orangehrm.tests.api;

import com.orangehrm.utils.ConfigReader;
import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("OrangeHRM API")
@Feature("Autenticacion")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginApiTest {

    @BeforeAll
    static void configurar() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
    }

    @Test
    @Order(1)
    @DisplayName("Login con credenciales validas retorna cookie de sesion")
    @Severity(SeverityLevel.BLOCKER)
    void testLoginExitoso() {
        Response response = given()
                .contentType(ContentType.URLENC)
                .formParam("username", ConfigReader.get("default.username"))
                .formParam("password", ConfigReader.get("default.password"))
                .redirects().follow(false)
                .when()
                .post("/web/index.php/auth/validate");

        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 302 || statusCode == 200,
                "El login debe retornar 302 o 200, se obtuvo: " + statusCode);

        String cookies = response.getHeaders().toString();
        assertTrue(cookies.contains("orangehrm") || cookies.contains("PHPSESSID"),
                "La respuesta debe contener una cookie de sesion");
    }

    @Test
    @Order(2)
    @DisplayName("Login con credenciales invalidas es rechazado")
    @Severity(SeverityLevel.CRITICAL)
    void testLoginFallido() {
        Response response = given()
                .contentType(ContentType.URLENC)
                .formParam("username", "usuarioInvalido")
                .formParam("password", "claveInvalida")
                .redirects().follow(true)
                .when()
                .post("/web/index.php/auth/validate");

        String body = response.getBody().asString();
        assertTrue(body.contains("Invalid credentials") || response.getStatusCode() != 200
                        || body.contains("login"),
                "Un login invalido no debe otorgar acceso al sistema");
    }
}
