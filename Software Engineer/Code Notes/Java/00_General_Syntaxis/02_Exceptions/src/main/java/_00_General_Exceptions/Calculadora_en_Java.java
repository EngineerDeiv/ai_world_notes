package _00_General_Exceptions;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Calculadora_en_Java {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        try {
            while (true) {
                System.out.println("""
                        1. Sumar
                        2. Restar
                        3. Multiplicar
                        4. Dividir
                        5. Potencia
                        6. Raíz cuadrada
                        7. Logaritmo decimal
                        8. Convertir un entero a binario
                        9. Salir
                        """);
                int opcion = leerEntero(input, "Elige una opción");
                try {
                    switch (opcion) {
                        case 1, 2, 3, 4, 5 -> {
                            double[] numeros = obtenerNumeros(input);
                            double resultado = calcular(opcion, numeros[0], numeros[1]);
                            System.out.println("Resultado: " + resultado);
                        }
                        case 6 -> {
                            double numero = leerReal(input, "Número para la raíz");
                            if (numero < 0) {
                                throw new IllegalArgumentException("La raíz cuadrada real requiere un número mayor o igual a cero.");
                            }
                            System.out.println("Resultado de la raíz: " + Math.sqrt(numero));
                        }
                        case 7 -> {
                            double numero = leerReal(input, "Número para el logaritmo");
                            if (numero <= 0) {
                                throw new IllegalArgumentException("El logaritmo real requiere un número mayor que cero.");
                            }
                            System.out.println("Resultado del logaritmo: " + Math.log10(numero));
                        }
                        case 8 -> {
                            int numero = leerEntero(input, "Entero para convertir");
                            System.out.println("Representación binaria sin signo: " + Integer.toBinaryString(numero));
                        }
                        case 9 -> {
                            System.out.println("Saliendo del programa.");
                            return;
                        }
                        default -> System.out.println("Opción inválida. Intenta de nuevo.");
                    }
                } catch (IllegalArgumentException error) {
                    System.out.println("Error: " + error.getMessage());
                }
                System.out.println();
            }
        } catch (NoSuchElementException error) {
            System.out.println("Fin de la entrada.");
        }
    }

    private static String leerLinea(Scanner input, String mensaje) {
        while (true) {
            System.out.print(mensaje + ": ");
            String texto = input.nextLine().strip();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("La entrada está vacía.");
        }
    }

    private static int leerEntero(Scanner input, String mensaje) {
        while (true) {
            String texto = leerLinea(input, mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException error) {
                System.out.println("Ingresa un entero válido.");
            }
        }
    }

    private static double leerReal(Scanner input, String mensaje) {
        while (true) {
            String texto = leerLinea(input, mensaje + " (usa punto decimal)");
            try {
                double numero = Double.parseDouble(texto);
                if (Double.isFinite(numero)) {
                    return numero;
                }
                System.out.println("Ingresa un número finito.");
            } catch (NumberFormatException error) {
                System.out.println("Ingresa un número válido.");
            }
        }
    }

    public static double[] obtenerNumeros(Scanner input) {
        return new double[] {
                leerReal(input, "Primer número"),
                leerReal(input, "Segundo número")
        };
    }

    private static double calcular(int opcion, double numero1, double numero2) {
        return switch (opcion) {
            case 1 -> sumar(numero1, numero2);
            case 2 -> restar(numero1, numero2);
            case 3 -> multiplicar(numero1, numero2);
            case 4 -> dividir(numero1, numero2);
            case 5 -> potenciar(numero1, numero2);
            default -> throw new IllegalArgumentException("Operación inválida.");
        };
    }

    public static double sumar(double numero1, double numero2) {
        return numero1 + numero2;
    }

    public static double restar(double numero1, double numero2) {
        return numero1 - numero2;
    }

    public static double multiplicar(double numero1, double numero2) {
        return numero1 * numero2;
    }

    public static double dividir(double numero1, double numero2) {
        // La división con double sigue IEEE 754. Este ejercicio valida el divisor.
        if (numero2 == 0) {
            // throw lanza la excepción. throws es opcional para IllegalArgumentException.
            throw new IllegalArgumentException("El divisor debe ser distinto de cero.");
        }
        return numero1 / numero2;
    }

    public static double potenciar(double base, double exponente) {
        // Math.pow(0, 0) devuelve 1.0. El ejercicio rechaza este caso por elección.
        if (base == 0 && exponente == 0) {
            throw new IllegalArgumentException("Este ejercicio no admite cero elevado a cero.");
        }
        double resultado = Math.pow(base, exponente);
        if (Double.isNaN(resultado)) {
            throw new IllegalArgumentException("La potencia no tiene resultado real para estos operandos.");
        }
        return resultado;
    }
}
