package OOP_01_class_and_objects;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class AgregarProductos {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Ingrese la categoría del producto:");
            String categoria = input.nextLine().strip();
            System.out.println("Ingrese el nombre del producto:");
            String nombreProducto = input.nextLine().strip();
            System.out.println("Ingrese el precio (use punto decimal):");
            BigDecimal precioProducto = new BigDecimal(input.nextLine().strip());
            System.out.println("Ingrese la cantidad en bodega:");
            int cantidadEnBodega = Integer.parseInt(input.nextLine().strip());

            // new crea una instancia de la clase. El método de instancia se invoca sobre producto.
            Class_Product producto = new Class_Product(categoria, nombreProducto, precioProducto, cantidadEnBodega);
            producto.mostrarInfo();
            producto.aplicarBono();
        } catch (NumberFormatException | ArithmeticException e) {
            System.out.println("Ingrese un precio con hasta dos decimales y una cantidad entera.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("Fin de la entrada.");
        }
    }
}
