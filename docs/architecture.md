# Arquitectura del Proyecto

## Patron de Diseno

**Page Object Model (POM):** Cada pagina de OrangeHRM tiene su propia clase que encapsula selectores y acciones. `BasePage` provee metodos comunes (click, sendKeys, wait, scroll).

## Flujo E2E

```
LoginPage -> PIMPage -> EmployeeProfilePage -> DirectoryPage
    |           |              |                    |
    login()     addEmployee()  uploadPhoto()        searchByName()
```

## API Architecture

```
RestAssured RequestSpecification (con session cookies)
    |
    |-- LoginApiTest (autenticacion)
    +-- EmployeeApiTest (CRUD empleados)
```

## Perfiles Maven

- `local`: Chrome headless local (default)
- `browserstack`: Ejecucion remota en BrowserStack
- `ci`: Optimizado para GitHub Actions
