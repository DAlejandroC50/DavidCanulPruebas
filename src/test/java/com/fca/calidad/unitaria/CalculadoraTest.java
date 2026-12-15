package com.fca.calidad.unitaria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CalculadoraTest {

    private Calculadora calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new Calculadora();
    }

    @Test
    @DisplayName("Suma de dos números positivos")
    void sumaDosPositivos() {
        assertEquals(8.0, calculadora.suma(5.0, 3.0), 0.0001);
    }

    @Test
    @DisplayName("Suma de números negativos")
    void sumaDosNegativos() {
        assertEquals(-8.0, calculadora.suma(-5.0, -3.0), 0.0001);
    }

    @Test
    @DisplayName("Suma con cero")
    void sumaConCero() {
        assertEquals(7.5, calculadora.suma(7.5, 0.0), 0.0001);
    }

    @Test
    @DisplayName("Suma de números decimales")
    void sumaDecimales() {
        assertEquals(5.75, calculadora.suma(2.25, 3.5), 0.0001);
    }

    @Test
    @DisplayName("Resta de dos números positivos")
    void restaDosPositivos() {
        assertEquals(2.0, calculadora.resta(5.0, 3.0), 0.0001);
    }

    @Test
    @DisplayName("Resta cuyo resultado es negativo")
    void restaResultadoNegativo() {
        assertEquals(-4.0, calculadora.resta(3.0, 7.0), 0.0001);
    }

    @Test
    @DisplayName("Resta con cero")
    void restaConCero() {
        assertEquals(-9.25, calculadora.resta(-9.25, 0.0), 0.0001);
    }

    @Test
    @DisplayName("Resta de números decimales")
    void restaDecimales() {
        assertEquals(1.25, calculadora.resta(4.5, 3.25), 0.0001);
    }

    @Test
    @DisplayName("Multiplicación de dos números positivos")
    void multiplicaDosPositivos() {
        assertEquals(15.0, calculadora.multiplica(5.0, 3.0), 0.0001);
    }

    @Test
    @DisplayName("Multiplicación de números negativos")
    void multiplicaDosNegativos() {
        assertEquals(12.0, calculadora.multiplica(-4.0, -3.0), 0.0001);
    }

    @Test
    @DisplayName("Multiplicación por cero")
    void multiplicaPorCero() {
        assertEquals(0.0, calculadora.multiplica(9.75, 0.0), 0.0001);
    }

    @Test
    @DisplayName("Multiplicación de números decimales")
    void multiplicaDecimales() {
        assertEquals(7.5, calculadora.multiplica(2.5, 3.0), 0.0001);
    }

    @Test
    @DisplayName("División de dos números positivos")
    void divideDosPositivos() {
        assertEquals(2.5, calculadora.divide(5.0, 2.0), 0.0001);
    }

    @Test
    @DisplayName("División con resultado negativo")
    void divideResultadoNegativo() {
        assertEquals(-3.0, calculadora.divide(-9.0, 3.0), 0.0001);
    }

    @Test
    @DisplayName("División de cero")
    void divideCero() {
        assertEquals(0.0, calculadora.divide(0.0, 4.0), 0.0001);
    }

    @Test
    @DisplayName("División entre cero produce infinito")
    void divideEntreCero() {
        double resultado = calculadora.divide(8.0, 0.0);
        assertTrue(Double.isInfinite(resultado));
    }
}
