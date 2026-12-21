package _00_bassic_exercises;

import java.util.NoSuchElementException;
import java.util.Scanner;
import util.EntradaConsola;

public class Convert_Temperatures {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            EntradaConsola entrada = new EntradaConsola(input);
            double celsius = entrada.leerDecimal("Ingrese la temperatura en grados Celsius:",
                    -273.15, Double.MAX_VALUE);
            int option;
            do {
                option = entrada.leerEntero("1. Fahrenheit\n2. Kelvin\n3. Rankine\n4. Salir", 1, 4);
                switch (option) {
                    case 1 -> System.out.println("Fahrenheit: " + convert_to_Fahrenheit(celsius));
                    case 2 -> System.out.println("Kelvin: " + convert_to_Kelvin(celsius));
                    case 3 -> System.out.println("Rankine: " + convert_to_Rankine(celsius));
                    case 4 -> System.out.println("Saliendo del programa...");
                }
            } while (option != 4);
        } catch (NoSuchElementException e) {
            System.out.println(e.getMessage());
        }
    }

    public static double convert_to_Fahrenheit(double celsius) {
        return celsius * (9.0 / 5.0) + 32;
    }

    public static double convert_to_Kelvin(double celsius) {
        return celsius + 273.15;
    }

    public static double convert_to_Rankine(double celsius) {
        return convert_to_Kelvin(celsius) * (9.0 / 5.0);
    }
}
