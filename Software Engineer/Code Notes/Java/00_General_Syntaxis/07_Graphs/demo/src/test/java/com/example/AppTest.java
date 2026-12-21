package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

public class AppTest {

    @Test
    @ResourceLock(Resources.SYSTEM_OUT)
    public void avisaQueElEjercicioEstaPendiente() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream consola = System.out;
        try (PrintStream captura = new PrintStream(salida, true, StandardCharsets.UTF_8)) {
            System.setOut(captura);
            App.main(new String[0]);
        } finally {
            System.setOut(consola);
        }

        assertEquals("Ejercicio de grafos pendiente." + System.lineSeparator(), salida.toString(StandardCharsets.UTF_8));
    }
}
