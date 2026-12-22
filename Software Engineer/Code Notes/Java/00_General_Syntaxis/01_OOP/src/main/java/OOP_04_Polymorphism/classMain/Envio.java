package OOP_04_Polymorphism.classMain;

import OOP_04_Polymorphism.Categorias.Categorias;
import OOP_04_Polymorphism.PrecioCuidad.PrecioCiudad;
import java.math.BigDecimal;

public class Envio {
    private final PrecioCiudad precioCiudad;
    private final Categorias categoria;
    private final String nombreProducto;
    private final String descripcion;
    private final int cantidad;
    private final BigDecimal precioProducto;
    private final BigDecimal cargoEnvio;
    private final BigDecimal precioTotal;

    public Envio(PrecioCiudad precioCiudad, Categorias categoria, String nombreProducto, String descripcion,
                 int cantidad, BigDecimal precioProducto) {
        this.precioCiudad = precioCiudad;
        this.categoria = categoria;
        this.nombreProducto = nombreProducto;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioProducto = precioProducto;

        // La regla del ejercicio multiplica el importe base por el factor adimensional de la ciudad.
        this.cargoEnvio = categoria.obtenerImporteBase().multiply(BigDecimal.valueOf(precioCiudad.obtenerFactorCiudad()));
        this.precioTotal = cargoEnvio.add(precioProducto.multiply(BigDecimal.valueOf(cantidad)));
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    public String getDetallesEnvio() {
        return "Detalles del envío:\n"
                + "Categoría: " + categoria.obtenerNombreCategoria() + "\n"
                + "Importe base de la categoría: $" + categoria.obtenerImporteBase().toPlainString() + "\n"
                + "Ciudad: " + precioCiudad.obtenerCiudad() + "\n"
                + "Factor de ciudad: " + precioCiudad.obtenerFactorCiudad() + "\n"
                + "Cargo de envío: $" + cargoEnvio.toPlainString() + "\n"
                + "Producto: " + nombreProducto + "\n"
                + "Descripción: " + descripcion + "\n"
                + "Cantidad: " + cantidad + "\n"
                + "Precio unitario: $" + precioProducto.toPlainString() + "\n"
                + "Precio total: $" + precioTotal.toPlainString() + "\n";
    }
}
