package com.orangehrm.tests.api;

import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.TestDataProvider;
import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("OrangeHRM API")
@Feature("Gestion de Empleados")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EmployeeApiTest {

    private static Cookies sessionCookies;
    private static RequestSpecification authSpec;
    private static int createdEmployeeNumber;

    // Datos de prueba con nombres reales en espanol
    private static final String NOMBRE_EMPLEADO = TestDataProvider.nombreUnico();
    private static final String APELLIDO_EMPLEADO = TestDataProvider.apellidoAleatorio();

    @BeforeAll
    static void autenticarYConfigurar() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");

        // Paso 1: Obtener la pagina de login para extraer el token CSRF y la cookie de sesion
        Response respuestaLogin = given()
                .redirects().follow(true)
                .when()
                .get("/web/index.php/auth/login");

        Cookies cookiesLogin = respuestaLogin.getDetailedCookies();
        String htmlLogin = respuestaLogin.getBody().asString();

        // Extraer el token CSRF del HTML de la pagina de login (:token="\"<token>\"")
        String csrfToken = null;
        String tokenMarker = ":token=\"&quot;";
        int tokenStart = htmlLogin.indexOf(tokenMarker);
        if (tokenStart != -1) {
            tokenStart += tokenMarker.length();
            int tokenEnd = htmlLogin.indexOf("&quot;\"", tokenStart);
            if (tokenEnd != -1) {
                csrfToken = htmlLogin.substring(tokenStart, tokenEnd);
            }
        }

        // Paso 2: Enviar credenciales con el token CSRF para autenticarse
        Response respuestaValidacion = given()
                .cookies(cookiesLogin)
                .contentType(ContentType.URLENC)
                .formParam("_token", csrfToken)
                .formParam("username", ConfigReader.get("default.username"))
                .formParam("password", ConfigReader.get("default.password"))
                .redirects().follow(false)
                .when()
                .post("/web/index.php/auth/validate");

        Cookies cookiesAutenticadas = respuestaValidacion.getDetailedCookies();

        // Paso 3: Navegar al dashboard para establecer la sesion completa
        given()
                .cookies(cookiesAutenticadas)
                .redirects().follow(true)
                .when()
                .get("/web/index.php/dashboard/index");

        // Construir la especificacion de request autenticada para reutilizar en los tests
        sessionCookies = cookiesAutenticadas;
        authSpec = given()
                .cookies(sessionCookies)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    @Test
    @Order(1)
    @DisplayName("Crear empleado via API retorna numero de empleado")
    @Severity(SeverityLevel.CRITICAL)
    void testCrearEmpleado() {
        String body = """
                {
                    "firstName": "%s",
                    "lastName": "%s"
                }
                """.formatted(NOMBRE_EMPLEADO, APELLIDO_EMPLEADO);

        Response response = given()
                .spec(authSpec)
                .body(body)
                .when()
                .post("/web/index.php/api/v2/pim/employees");

        assertEquals(200, response.getStatusCode(),
                "La creacion del empleado debe retornar status 200");

        createdEmployeeNumber = response.jsonPath().getInt("data.empNumber");
        assertTrue(createdEmployeeNumber > 0,
                "El numero de empleado debe ser positivo: " + createdEmployeeNumber);

        response.then()
                .body("data.firstName", equalTo(NOMBRE_EMPLEADO))
                .body("data.lastName", equalTo(APELLIDO_EMPLEADO));
    }

    @Test
    @Order(2)
    @DisplayName("Obtener empleado por numero retorna datos correctos")
    @Severity(SeverityLevel.CRITICAL)
    void testObtenerEmpleadoPorId() {
        assertTrue(createdEmployeeNumber > 0, "El empleado debe haberse creado primero");

        given()
                .spec(authSpec)
                .when()
                .get("/web/index.php/api/v2/pim/employees/" + createdEmployeeNumber)
                .then()
                .statusCode(200)
                .body("data.firstName", equalTo(NOMBRE_EMPLEADO))
                .body("data.lastName", equalTo(APELLIDO_EMPLEADO));
    }

    @Test
    @Order(3)
    @DisplayName("Buscar empleado por nombre retorna resultados")
    @Severity(SeverityLevel.NORMAL)
    void testBuscarEmpleado() {
        given()
                .spec(authSpec)
                .queryParam("nameOrId", NOMBRE_EMPLEADO)
                .when()
                .get("/web/index.php/api/v2/pim/employees")
                .then()
                .statusCode(200)
                .body("data", hasSize(greaterThan(0)));
    }
}
