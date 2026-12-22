package util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Predicate;

public final class EntradaConsola {
    private final Scanner entrada;

    public EntradaConsola(Scanner entrada) {
        this.entrada = entrada;
    }

    public String leerTexto(String mensaje) {
        return leer(mensaje, texto -> texto, texto -> !texto.isEmpty(), "Ingrese un texto.");
    }

    public int leerEntero(String mensaje, int minimo, int maximo) {
        return leer(mensaje, Integer::parseInt, valor -> valor >= minimo && valor <= maximo,
                "Ingrese un entero entre " + minimo + " y " + maximo + ".");
    }

    public double leerDecimal(String mensaje, double minimo, double maximo) {
        return leer(mensaje, Double::parseDouble,
                valor -> Double.isFinite(valor) && valor >= minimo && valor <= maximo,
                "Ingrese un número finito dentro del rango indicado. Use punto decimal.");
    }

    public BigDecimal leerImporte(String mensaje) {
        return leer(mensaje, texto -> new BigDecimal(texto).setScale(2, RoundingMode.UNNECESSARY),
                importe -> importe.signum() >= 0,
                "Ingrese un importe no negativo, con punto y hasta dos decimales.");
    }

    private <T> T leer(String mensaje, Function<String, T> convertir, Predicate<T> esValido, String error) {
        while (true) {
            System.out.println(mensaje);
            if (!entrada.hasNextLine()) {
                throw new NoSuchElementException("Fin de la entrada.");
            }
            String linea = entrada.nextLine().strip();
            try {
                T valor = convertir.apply(linea);
                if (esValido.test(valor)) {
                    return valor;
                }
            } catch (NumberFormatException | ArithmeticException e) {
                // Una entrada inválida vuelve a pedir el mismo campo.
            }
            System.out.println(error);
        }
    }
}
