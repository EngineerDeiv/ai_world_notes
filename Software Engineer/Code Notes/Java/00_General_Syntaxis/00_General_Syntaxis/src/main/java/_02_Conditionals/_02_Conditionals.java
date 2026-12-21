package _02_Conditionals;

import java.util.LinkedList;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.Scanner;
import java.util.TreeMap;
import util.EntradaConsola;

public class _02_Conditionals {
    private record Estudiante(String nombre, Queue<Double> notas) {}

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            EntradaConsola entrada = new EntradaConsola(input);
            Map<Integer, Estudiante> estudiantes = new TreeMap<>();
            int cantidadEstudiantes = entrada.leerEntero("¿Cuántos estudiantes desea registrar?", 0, Integer.MAX_VALUE);

            for (int i = 0; i < cantidadEstudiantes; i++) {
                String nombre = entrada.leerTexto("Ingrese el nombre del estudiante:");
                Queue<Double> notas = new LinkedList<>();
                for (int j = 0; j < 6; j++) {
                    notas.add(entrada.leerDecimal("Nota " + (j + 1) + " (0 a 100):", 0, 100));
                }
                estudiantes.put(i + 1, new Estudiante(nombre, notas));
            }

            for (Map.Entry<Integer, Estudiante> entry : estudiantes.entrySet()) {
                Estudiante estudiante = entry.getValue();
                double promedio = calcularPromedio(estudiante.notas());
                System.out.println("Estudiante " + entry.getKey() + ": " + estudiante.nombre());
                System.out.println("Notas: " + estudiante.notas());
                System.out.println("Promedio: " + promedio);
                System.out.println("Resultado: " + evaluarNotas(promedio));
            }
        } catch (NoSuchElementException e) {
            System.out.println(e.getMessage());
        }
    }

    public static double calcularPromedio(Queue<Double> notas) {
        if (notas.isEmpty()) {
            throw new IllegalArgumentException("Se requiere al menos una nota.");
        }
        double suma = 0;
        for (double nota : notas) {
            if (!notaValida(nota)) {
                throw new IllegalArgumentException("Las notas deben ser finitas y estar entre 0 y 100.");
            }
            suma += nota;
        }
        return suma / notas.size();
    }

    public static String evaluarNotas(double promedio) {
        if (!notaValida(promedio)) {
            return "Nota inválida";
        }
        if (promedio < 70) {
            return "Reprobado";
        }
        if (promedio < 90) {
            return "Aprobado";
        }
        return "Sobresaliente";
    }

    private static boolean notaValida(double valor) {
        return Double.isFinite(valor) && valor >= 0 && valor <= 100;
    }
}
