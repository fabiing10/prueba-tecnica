package com.orangehrm.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Random;

/**
 * Proveedor de datos de prueba con nombres y apellidos reales en espanol.
 * Lee los datos desde testdata/nombres.properties y selecciona valores aleatorios.
 */
public class TestDataProvider {

    private static final String[] NOMBRES;
    private static final String[] APELLIDOS;
    private static final Random RANDOM = new Random();

    static {
        Properties props = new Properties();
        try (InputStream input = TestDataProvider.class.getClassLoader()
                .getResourceAsStream("testdata/nombres.properties")) {
            if (input == null) {
                throw new RuntimeException("testdata/nombres.properties no encontrado en classpath");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar nombres.properties", e);
        }
        NOMBRES = props.getProperty("nombres").split(",");
        APELLIDOS = props.getProperty("apellidos").split(",");
    }

    /** Retorna un nombre aleatorio del listado */
    public static String nombreAleatorio() {
        return NOMBRES[RANDOM.nextInt(NOMBRES.length)];
    }

    /** Retorna un apellido aleatorio del listado */
    public static String apellidoAleatorio() {
        return APELLIDOS[RANDOM.nextInt(APELLIDOS.length)];
    }

    /**
     * Retorna un nombre unico: nombre real + sufijo numerico corto.
     * Ejemplo: "Carlos482" — real y unico para evitar colisiones en la demo.
     */
    public static String nombreUnico() {
        String nombre = nombreAleatorio();
        int sufijo = RANDOM.nextInt(900) + 100;
        return nombre + sufijo;
    }

    /** Genera un Employee ID aleatorio de 6 digitos */
    public static String employeeIdAleatorio() {
        return String.valueOf(RANDOM.nextInt(900000) + 100000);
    }
}
