package _00_bassic_exercises;

import java.util.NoSuchElementException;
import java.util.Scanner;
import util.EntradaConsola;

public class General_syntaxis {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            EntradaConsola entrada = new EntradaConsola(input);
            int opcionUsuario;

            do {
                opcionUsuario = entrada.leerEntero("1. Llenar formulario\n2. Salir", 1, 2);
                switch (opcionUsuario) {
                    case 1:
                        formulario(entrada);
                        break;
                    case 2:
                        System.out.println("Saliendo del programa...");
                        break;
                }
            } while (opcionUsuario != 2);
        } catch (NoSuchElementException e) {
            System.out.println(e.getMessage());
        }
    }

    // static declara un método de clase. void indica que carece de valor de retorno.
    public static void formulario(EntradaConsola entrada) {
        String nombre = entrada.leerTexto("Ingrese su nombre:");
        int edad = entrada.leerEntero("Ingrese su edad:", 0, Integer.MAX_VALUE);

        System.out.println("Su nombre es " + nombre + " y su edad es " + edad + ".");
        if (edad < 18) {
            System.out.println("Está por debajo de los 18 años.");
        } else {
            System.out.println("Tiene 18 años o más.");
        }
    }
}
