package _01_Linear_data_structures;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

public class Z_01 {
    public static void main(String[] args) {
        Queue<String> pedidosSucursalDiez = new ArrayDeque<>();
        pedidosSucursalDiez.offer("Pedido 1001");
        pedidosSucursalDiez.offer("Pedido 1002");

        Queue<String> pedidosSucursalDos = new ArrayDeque<>();
        pedidosSucursalDos.offer("Pedido 1003");

        Map<Integer, Queue<String>> colasPorSucursal = new TreeMap<>();
        colasPorSucursal.put(10, pedidosSucursalDiez);
        colasPorSucursal.put(2, pedidosSucursalDos);

        for (Map.Entry<Integer, Queue<String>> entrada : colasPorSucursal.entrySet()) {
            System.out.println("Sucursal " + entrada.getKey() + " | Pedidos: " + entrada.getValue());
        }
    }
}
