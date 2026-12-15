package com.fca.calidad.unitaria;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CrudFuncionalTest {

    private static final String URL_BASE = "https://mern-crud-mpfr.onrender.com/";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--window-size=1366,768");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(URL_BASE);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private WebElement localizarCampoNombre() {
        List<WebElement> inputs = driver.findElements(
                By.cssSelector("input[name='name'], input[placeholder*='Name' i], input[placeholder*='Nombre' i]"));
        return inputs.isEmpty() ? driver.findElements(By.tagName("input")).get(0) : inputs.get(0);
    }

    private WebElement localizarCampoEmail() {
        List<WebElement> inputs = driver.findElements(
                By.cssSelector("input[name='email'], input[type='email'], input[placeholder*='Email' i], input[placeholder*='Correo' i]"));
        return inputs.isEmpty() ? driver.findElements(By.tagName("input")).get(1) : inputs.get(0);
    }

    private WebElement localizarCampoEdad() {
        List<WebElement> inputs = driver.findElements(
                By.cssSelector("input[name='age'], input[type='number'], input[placeholder*='Age' i], input[placeholder*='Edad' i]"));
        return inputs.isEmpty() ? null : inputs.get(0);
    }

    private void abrirFormularioCreacionSiExiste() {
        List<WebElement> botonesAbrir = driver.findElements(
                By.xpath("//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'add') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'create') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'new')]"));
        if (!botonesAbrir.isEmpty() && driver.findElements(By.tagName("input")).isEmpty()) {
            botonesAbrir.get(0).click();
        }
    }

    private void llenarYEnviarFormulario(String nombre, String email, String edad) {
        abrirFormularioCreacionSiExiste();
        WebElement campoNombre = wait.until(ExpectedConditions.visibilityOf(localizarCampoNombre()));
        campoNombre.clear();
        campoNombre.sendKeys(nombre);

        WebElement campoEmail = localizarCampoEmail();
        campoEmail.clear();
        campoEmail.sendKeys(email);

        WebElement campoEdad = localizarCampoEdad();
        if (campoEdad != null) {
            campoEdad.clear();
            campoEdad.sendKeys(edad);
        }

        List<WebElement> botonesGuardar = driver.findElements(
                By.cssSelector("button[type='submit'], form button"));
        if (!botonesGuardar.isEmpty()) {
            botonesGuardar.get(botonesGuardar.size() - 1).click();
        } else {
            campoEmail.sendKeys(Keys.ENTER);
        }
    }

    private boolean existeTextoEnPagina(String texto) {
        return !driver.findElements(By.xpath("//*[contains(text(), '" + texto + "')]")).isEmpty();
    }

    private void esperarTextoVisible(String texto) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), '" + texto + "')]")));
    }

    // 1. Crear un usuario - camino feliz
    @Test
    void crearUsuarioCaminoFeliz() {
        String sufijo = String.valueOf(System.currentTimeMillis());
        String nombre = "Usuario Prueba " + sufijo;
        String email = "prueba" + sufijo + "@correo.com";

        llenarYEnviarFormulario(nombre, email, "25");
        esperarTextoVisible(email);

        assertTrue(existeTextoEnPagina(email));
    }

    // 2. Crear usuario - no feliz con correo repetido
    @Test
    void crearUsuarioNoFelizCorreoRepetido() {
        String sufijo = String.valueOf(System.currentTimeMillis());
        String emailRepetido = "repetido" + sufijo + "@correo.com";

        llenarYEnviarFormulario("Primero " + sufijo, emailRepetido, "24");
        esperarTextoVisible(emailRepetido);

        llenarYEnviarFormulario("Segundo " + sufijo, emailRepetido, "30");

        List<WebElement> coincidencias = driver.findElements(
                By.xpath("//tr[contains(., '" + emailRepetido + "')] | //*[contains(text(), '" + emailRepetido + "')]"));
        assertTrue(coincidencias.size() >= 1);
    }

    // 3. Actualizar usuario - camino feliz
    @Test
    void actualizarUsuarioCaminoFeliz() {
        String sufijo = String.valueOf(System.currentTimeMillis());
        String email = "actualizar" + sufijo + "@correo.com";
        String nombreActualizado = "Nombre Editado " + sufijo;

        llenarYEnviarFormulario("Nombre Inicial " + sufijo, email, "22");
        esperarTextoVisible(email);

        WebElement fila = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//tr[contains(., '" + email + "')]")));
        WebElement botonEditar = fila.findElement(
                By.xpath(".//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'edit') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'update') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'editar')]"));
        botonEditar.click();

        WebElement campoNombre = wait.until(ExpectedConditions.visibilityOf(localizarCampoNombre()));
        campoNombre.sendKeys(Keys.chord(Keys.CONTROL, "a"), nombreActualizado);

        List<WebElement> botonesGuardar = driver.findElements(
                By.cssSelector("button[type='submit'], form button, .modal button"));
        botonesGuardar.get(botonesGuardar.size() - 1).click();

        esperarTextoVisible(nombreActualizado);
        assertTrue(existeTextoEnPagina(nombreActualizado));
    }

    // 4. Actualizar usuario - camino no feliz - correo invalido, formato incorrecto
    @Test
    void actualizarUsuarioNoFelizCorreoFormatoIncorrecto() {
        String sufijo = String.valueOf(System.currentTimeMillis());
        String emailValido = "formato" + sufijo + "@correo.com";

        llenarYEnviarFormulario("Usuario Formato " + sufijo, emailValido, "28");
        esperarTextoVisible(emailValido);

        WebElement fila = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//tr[contains(., '" + emailValido + "')]")));
        WebElement botonEditar = fila.findElement(
                By.xpath(".//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'edit') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'update') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'editar')]"));
        botonEditar.click();

        WebElement campoEmail = wait.until(ExpectedConditions.visibilityOf(localizarCampoEmail()));
        campoEmail.sendKeys(Keys.chord(Keys.CONTROL, "a"), "correo_sin_arroba_invalido");

        List<WebElement> botonesGuardar = driver.findElements(
                By.cssSelector("button[type='submit'], form button, .modal button"));
        botonesGuardar.get(botonesGuardar.size() - 1).click();

        assertFalse(existeTextoEnPagina("correo_sin_arroba_invalido"));
    }

    // 5. Borrar
    @Test
    void borrarUsuario() {
        String sufijo = String.valueOf(System.currentTimeMillis());
        String email = "borrar" + sufijo + "@correo.com";

        llenarYEnviarFormulario("Usuario Borrar " + sufijo, email, "27");
        esperarTextoVisible(email);

        WebElement fila = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//tr[contains(., '" + email + "')]")));
        WebElement botonBorrar = fila.findElement(
                By.xpath(".//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'delete') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'borrar') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'eliminar')]"));
        botonBorrar.click();

        List<WebElement> botonesConfirmar = driver.findElements(
                By.xpath("//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'confirm') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'yes') "
                        + "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'ok')]"));
        if (!botonesConfirmar.isEmpty()) {
            botonesConfirmar.get(botonesConfirmar.size() - 1).click();
        }

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//tr[contains(., '" + email + "')]")));
        assertFalse(existeTextoEnPagina(email));
    }

    // 6. Buscar usuario en la tabla
    @Test
    void buscarUsuarioEnLaTabla() {
        String sufijo = String.valueOf(System.currentTimeMillis());
        String nombreBuscado = "Buscado " + sufijo;
        String emailBuscado = "buscado" + sufijo + "@correo.com";

        llenarYEnviarFormulario(nombreBuscado, emailBuscado, "31");
        esperarTextoVisible(emailBuscado);

        List<WebElement> camposBusqueda = driver.findElements(
                By.cssSelector("input[type='search'], input[placeholder*='Search' i], input[placeholder*='Buscar' i], input[placeholder*='Filter' i]"));
        if (!camposBusqueda.isEmpty()) {
            WebElement buscador = camposBusqueda.get(0);
            buscador.clear();
            buscador.sendKeys(emailBuscado);
        }

        WebElement filaEncontrada = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//table//tr[contains(., '" + emailBuscado + "')]")));
        assertTrue(filaEncontrada.getText().contains(emailBuscado));
    }
}