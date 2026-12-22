package _01_Linear_data_structures;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;

public class Queues_and_Deques {
    public static void main(String[] args) {
        System.out.println("Deque permite agregar y retirar por ambos extremos. Puede modelar FIFO o LIFO.");
        Deque<String> libros = new ArrayDeque<>();
        libros.addLast("WWZ");
        libros.addLast("Guerra InterEstelar");
        libros.addLast("Gaiden Jiraiya el valiente");
        libros.addFirst("Z HALO");

        System.out.println("Libros: " + libros);
        System.out.println("Retirado del inicio: " + libros.removeFirst());
        System.out.println("Retirado del final: " + libros.removeLast());
        System.out.println("Libros restantes: " + libros);

        ejemplo_con_queue();
    }

    public static void ejemplo_con_queue() {
        // ArrayDeque ofrece FIFO al utilizar las operaciones de Queue.
        Queue<Integer> importes = new ArrayDeque<>();
        importes.offer(1002);
        importes.offer(2300);
        importes.offer(10000);

        System.out.println("Primero en la cola: " + importes.peek());
        System.out.println("Retirado de la cola: " + importes.poll());
        System.out.println("Siguiente en la cola: " + importes.peek());
    }
}
