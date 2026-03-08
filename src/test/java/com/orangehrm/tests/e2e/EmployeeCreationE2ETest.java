package com.orangehrm.tests.e2e;

import com.orangehrm.config.TestBase;
import com.orangehrm.pages.*;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.TestDataProvider;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Epic("OrangeHRM E2E")
@Feature("Gestion de Empleados")
public class EmployeeCreationE2ETest extends TestBase {

    @Test
    @DisplayName("Flujo completo de creacion de empleado: Login, Crear, Subir Foto, Buscar en Directorio")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Crear empleado y verificar en directorio")
    void testFlujoCompletoCreacionEmpleado() {
        // Generar datos de prueba con nombres reales en espanol
        String nombre = TestDataProvider.nombreUnico();
        String apellido = TestDataProvider.apellidoAleatorio();

        // Paso 1: Iniciar sesion con credenciales de administrador
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(
                ConfigReader.get("default.username"),
                ConfigReader.get("default.password"));
        assertTrue(loginPage.isLoggedIn(),
                "El login debe ser exitoso — el dashboard debe ser visible");

        // Paso 2: Crear un nuevo empleado en el modulo PIM
        PIMPage pimPage = new PIMPage(driver);
        pimPage.navigateToPIM();
        pimPage.clickAddEmployee();
        String employeeId = pimPage.addEmployee(nombre, apellido);
        assertNotNull(employeeId, "Se debe generar un ID de empleado");
        assertFalse(employeeId.isEmpty(), "El ID de empleado no debe estar vacio");

        // Paso 3: Subir foto de perfil al empleado recien creado
        EmployeeProfilePage profilePage = new EmployeeProfilePage(driver);
        profilePage.navigateToPhotographPage();
        boolean cargaExitosa = profilePage.uploadPhoto(ConfigReader.get("profile.photo.path"));
        assertTrue(cargaExitosa, "La carga de la foto debe ser exitosa");

        // Paso 4: Buscar al empleado en el modulo Directorio y validar sus datos
        DirectoryPage directoryPage = new DirectoryPage(driver);
        directoryPage.navigateToDirectory();
        directoryPage.searchByName(nombre);
        assertTrue(directoryPage.hasResults(),
                "El directorio debe mostrar resultados para el empleado creado");
        String nombreResultado = directoryPage.getFirstResultName();
        assertTrue(nombreResultado.contains(nombre),
                "El resultado del directorio debe contener el nombre del empleado: " + nombre);
    }
}
