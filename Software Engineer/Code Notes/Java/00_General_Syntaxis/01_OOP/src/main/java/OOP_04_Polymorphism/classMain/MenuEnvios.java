package OOP_04_Polymorphism.classMain;

// Importación de precios por Ciudad
import OOP_04_Polymorphism.PrecioCuidad.EnvioCartagena;
import OOP_04_Polymorphism.PrecioCuidad.EnvioBogota;

// Importación de precios por Categorías
import OOP_04_Polymorphism.Categorias.CategoriaAlimentos;
import OOP_04_Polymorphism.Categorias.CategoriaFarmacos;
import OOP_04_Polymorphism.Categorias.CategoriaElectrodomesticos;

// Importación de estructuras de datos
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;

public class MenuEnvios {

    public static void main(String[] args) {
        Deque<Envio> listaEnvios = new ArrayDeque<>();
        // Creación de categorías
        CategoriaAlimentos alimentos = new CategoriaAlimentos();
        CategoriaFarmacos farmacos = new CategoriaFarmacos();
        CategoriaElectrodomesticos electrodomesticos = new CategoriaElectrodomesticos();

        // Precios por ciudad
        EnvioCartagena cartagenaPrecio = new EnvioCartagena();
        EnvioBogota bogotaPrecio = new EnvioBogota();

        // Creación de envíos
        Envio envio1 = new Envio(cartagenaPrecio, alimentos, "Arroz", "Bolsa de arroz de 1kg", 15, BigDecimal.valueOf(5000));
        Envio envio2 = new Envio(bogotaPrecio, farmacos, "Dolex Forte", "Tableta de 500mg", 20, BigDecimal.valueOf(10000));
        Envio envio3 = new Envio(bogotaPrecio, electrodomesticos, "Licuadora", "Licuadora de alta velocidad", 5, BigDecimal.valueOf(120000));

        // Agregar envíos a la lista en memoria
        agregarEnvio(listaEnvios, envio1);
        agregarEnvio(listaEnvios, envio2);
        agregarEnvio(listaEnvios, envio3);

        // Mostrar la lista de envíos
        mostrarListaEnvios(listaEnvios);
    }


    private static void agregarEnvio(Deque<Envio> listaEnvios, Envio envio) {
        listaEnvios.add(envio); // Añade el envío al final de la lista
        System.out.println("Envío añadido en memoria.\n");
    }

    private static void mostrarListaEnvios(Deque<Envio> listaEnvios) {
        System.out.println("\nEnvíos en memoria:\n");
        for (Envio envio : listaEnvios) {
            System.out.println(envio.getDetallesEnvio());
        }
    }
}
