/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package _03_LinkedHasMaps;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class MainMenu {
    public static void main(String[] args) {
        Map<Integer, String> envios = new LinkedHashMap<>();
        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.println("""
                        1. Crear envío
                        2. Listar envíos en orden de inserción
                        3. Editar envío
                        4. Eliminar envío
                        5. Salir
                        """);
                System.out.print("Seleccione una opción: ");
                try {
                    switch (Integer.parseInt(input.nextLine().strip())) {
                        case 1 -> {
                            int id = leerId(input);
                            if (envios.containsKey(id)) {
                                System.out.println("Ya existe un envío con ese ID.");
                            } else {
                                envios.put(id, leerDescripcion(input));
                                System.out.println("Envío añadido en memoria.");
                            }
                        }
                        case 2 -> {
                            if (envios.isEmpty()) {
                                System.out.println("No hay envíos.");
                            }
                            envios.forEach((id, descripcion) -> System.out.println(id + " - " + descripcion));
                        }
                        case 3 -> {
                            int id = leerId(input);
                            if (envios.containsKey(id)) {
                                envios.replace(id, leerDescripcion(input));
                                System.out.println("Envío actualizado.");
                            } else {
                                System.out.println("No hay un envío con ese ID.");
                            }
                        }
                        case 4 -> {
                            String eliminado = envios.remove(leerId(input));
                            System.out.println(eliminado == null ? "No hay un envío con ese ID." : "Envío eliminado.");
                        }
                        case 5 -> {
                            System.out.println("Saliendo del programa.");
                            return;
                        }
                        default -> System.out.println("Opción inválida.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Ingrese un número entero.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Fin de la entrada.");
        }
    }

    private static int leerId(Scanner input) {
        System.out.print("Ingrese ID: ");
        return Integer.parseInt(input.nextLine().strip());
    }

    private static String leerDescripcion(Scanner input) {
        System.out.print("Ingrese la descripción del envío: ");
        return input.nextLine();
    }
}
