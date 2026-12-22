package OOP_01_class_and_objects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class consultoriaEmpleados {

    public static void main(String[] args) {
        // Crear una lista de empleados
        List<Empleado> empleados = new ArrayList<>();
        
        // Agregar varios empleados a la lista
        empleados.add(new Empleado("Jose Gonzalez", BigDecimal.valueOf(4500)));
        empleados.add(new Empleado("Maria Perez", BigDecimal.valueOf(2800)));
        empleados.add(new Empleado("Carlos Ruiz", BigDecimal.valueOf(3200)));
        empleados.add(new Empleado("Ana Lopez", BigDecimal.valueOf(1500)));
        empleados.add(new Empleado("Luis Martinez", BigDecimal.valueOf(4000)));
        empleados.add(new Empleado("Laura Fernandez", BigDecimal.valueOf(2200)));
        empleados.add(new Empleado("Andres Lozano", BigDecimal.valueOf(3000)));
        
        
        System.out.println("LISTA DE EMPLEADOS: \n");
        int i = 0;
        System.out.println("Lista de empleados:");
        for (Empleado cadaEmpleado : empleados) {
            i += 1;
            System.out.println(i + ". " + cadaEmpleado.mostrarInformacion());
            }

        // Filtrar empleados según el umbral del ejercicio.
        System.out.println("\nEMPLEADOS QUE ALCANZAN EL UMBRAL DEL EJERCICIO\n");
        
        empleados.stream()
                 .filter(Empleado::alcanzaUmbralDelEjercicio)
                 .forEach(Empleado::mostrarResultadoUmbral);
    }
}
