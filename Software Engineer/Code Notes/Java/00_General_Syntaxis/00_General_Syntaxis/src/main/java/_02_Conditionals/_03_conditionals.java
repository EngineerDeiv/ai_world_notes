package _02_Conditionals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import util.EntradaConsola;

public class _03_conditionals {
    private record Empleado(String nombre, BigDecimal salario, int anosExp) {}

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            EntradaConsola entrada = new EntradaConsola(input);
            List<Empleado> empleados = new ArrayList<>();
            int opcionUser;

            do {
                opcionUser = entrada.leerEntero("1. Crear empleado\n2. Ver lista de empleados\n3. Salir", 1, 3);
                switch (opcionUser) {
                    case 1:
                        empleados.add(crearEmpleado(entrada));
                        break;
                    case 2:
                        verListaEmpleados(empleados);
                        break;
                    case 3:
                        System.out.println("Saliendo del programa...");
                        break;
                }
            } while (opcionUser != 3);
        } catch (NoSuchElementException e) {
            System.out.println(e.getMessage());
        }
    }

    private static Empleado crearEmpleado(EntradaConsola entrada) {
        String nombre = entrada.leerTexto("Ingrese el nombre del empleado:");
        BigDecimal salario = entrada.leerImporte("Ingrese el salario del empleado (use punto decimal):");
        int anosExp = entrada.leerEntero("Ingrese los años de experiencia:", 0, Integer.MAX_VALUE);

        BigDecimal salarioMinimo = BigDecimal.valueOf(salarioMinimoDelEjercicio(anosExp));
        if (salario.compareTo(salarioMinimo) < 0) {
            System.out.println("Salario por debajo del mínimo del ejercicio: $" + salarioMinimo.toPlainString());
        } else {
            System.out.println("El salario cumple el mínimo del ejercicio.");
        }
        return new Empleado(nombre, salario, anosExp);
    }

    private static int salarioMinimoDelEjercicio(int anosExp) {
        return switch (anosExp) {
            case 0, 1 -> 1000;
            case 2 -> 1500;
            case 3 -> 2500;
            case 4 -> 5000;
            default -> 10000;
        };
    }

    private static void verListaEmpleados(List<Empleado> empleados) {
        if (empleados.isEmpty()) {
            System.out.println("Todavía no hay empleados registrados.");
        }
        for (Empleado empleado : empleados) {
            System.out.printf("%s | $%s | %d años de experiencia%n", empleado.nombre(),
                    empleado.salario().toPlainString(), empleado.anosExp());
        }
    }
}
