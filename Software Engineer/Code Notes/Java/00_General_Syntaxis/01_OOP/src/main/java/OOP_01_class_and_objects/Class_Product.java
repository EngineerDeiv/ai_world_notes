package OOP_01_class_and_objects;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Class_Product {
    private static final BigDecimal BONO_UNITARIO = BigDecimal.valueOf(4000);

    private final String categoria;
    private final String nombreProducto;
    private final BigDecimal precioProducto;
    private final int cantidadEnBodega;

    public Class_Product(String categoria, String nombreProducto, BigDecimal precioProducto, int cantidadEnBodega) {
        if (categoria.isBlank() || nombreProducto.isBlank() || precioProducto.signum() < 0 || cantidadEnBodega < 0) {
            throw new IllegalArgumentException("Ingrese categoría, nombre, precio y cantidad válidos.");
        }
        this.categoria = categoria;
        this.nombreProducto = nombreProducto;
        this.precioProducto = precioProducto.setScale(2, RoundingMode.UNNECESSARY);
        this.cantidadEnBodega = cantidadEnBodega;
    }

    public void mostrarInfo() {
        BigDecimal total = precioProducto.multiply(BigDecimal.valueOf(cantidadEnBodega));
        System.out.println("Categoría: " + categoria);
        System.out.println("Producto: " + nombreProducto);
        System.out.println("Precio unitario: $" + precioProducto.toPlainString());
        System.out.println("Cantidad en bodega: " + cantidadEnBodega);
        System.out.println("Precio total: $" + total.toPlainString());
    }

    public void aplicarBono() {
        if (!categoria.equalsIgnoreCase("farmacia") && !categoria.equalsIgnoreCase("insumosAlimenticios")) {
            System.out.println("La categoría queda fuera del bono del ejercicio.");
            return;
        }

        System.out.println("Bono unitario: $" + BONO_UNITARIO.toPlainString());
        BigDecimal precioTrasBono = precioProducto.subtract(BONO_UNITARIO);
        if (precioTrasBono.signum() > 0) {
            System.out.println("Precio unitario después del bono: $" + precioTrasBono.toPlainString());
        } else if (precioTrasBono.signum() < 0) {
            System.out.println("Saldo a favor por unidad: $" + precioTrasBono.abs().toPlainString());
        } else {
            System.out.println("El bono cubre el precio unitario.");
        }
    }
}
