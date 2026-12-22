/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package _02_TreeMaps;

import java.math.BigDecimal;
import java.util.TreeMap;

final class Empleado implements Comparable<Empleado> {
    private final int id;
    private String nombreCompleto;
    private int edad;
    private BigDecimal salario;

    // El TreeMap ordena por su clave Integer y conserva un empleado por ID.
    private static final TreeMap<Integer, Empleado> empleados = new TreeMap<>();

    // Constructor
    public Empleado(int id, String nombreCompleto, int edad, BigDecimal salario) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.edad = edad;
        this.salario = salario;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    // Sobrescribir toString para mostrar la información del empleado
    @Override
    public String toString() {
        return "ID: " + id + ", Nombre: " + nombreCompleto + ", Edad: " + edad + ", Salario: " + salario.toPlainString();
    }

    // El ID define el orden y la identidad del empleado.
    @Override
    public int compareTo(Empleado otro) {
        return Integer.compare(id, otro.id);
    }

    @Override
    public boolean equals(Object objeto) {
        return objeto instanceof Empleado otro && id == otro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    // Métodos estáticos para manejar el TreeMap
    public static void agregarEmpleado(int id, String nombre, int edad, BigDecimal salario) {
        if (empleados.containsKey(id)) {
            System.out.println("Error: El ID ya existe. No se puede agregar el empleado.");
            return;
        }
        Empleado nuevoEmpleado = new Empleado(id, nombre, edad, salario);
        empleados.put(id, nuevoEmpleado);
        System.out.println("Empleado agregado exitosamente.");
    }

    public static void mostrarEmpleados() {
        if (empleados.isEmpty()) {
            System.out.println("No hay empleados registrados.");
            return;
        }
        System.out.println("\nLista de Empleados:");
        for (Empleado empleado : empleados.values()) {
            System.out.println(empleado);
        }
    }

    public static void editarEmpleado(int id, String nuevoNombre, int nuevaEdad, BigDecimal nuevoSalario) {
        Empleado empleado = empleados.get(id);
        if (empleado == null) {
            System.out.println("Error: No existe un empleado con ese ID.");
            return;
        }
        empleado.setNombreCompleto(nuevoNombre);
        empleado.setEdad(nuevaEdad);
        empleado.setSalario(nuevoSalario);
        System.out.println("Empleado actualizado exitosamente.");
    }

    public static void eliminarEmpleado(int id) {
        if (empleados.remove(id) == null) {
            System.out.println("Error: No existe un empleado con ese ID.");
            return;
        }
        System.out.println("Empleado eliminado exitosamente.");
    }
}
