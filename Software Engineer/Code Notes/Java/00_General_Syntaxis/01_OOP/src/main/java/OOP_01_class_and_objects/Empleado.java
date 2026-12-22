package OOP_01_class_and_objects;

import java.math.BigDecimal;

public class Empleado {
    private static final BigDecimal UMBRAL_DEL_EJERCICIO = BigDecimal.valueOf(3000);

    private final String nombre;
    private final BigDecimal sueldo;

    public Empleado(String nombre, BigDecimal sueldo) {
        this.nombre = nombre;
        this.sueldo = sueldo;
    }

    public String mostrarInformacion() {
        return "Nombre: " + nombre + ", sueldo: $" + sueldo.toPlainString();
    }

    public boolean alcanzaUmbralDelEjercicio() {
        return sueldo.compareTo(UMBRAL_DEL_EJERCICIO) >= 0;
    }

    public void mostrarResultadoUmbral() {
        System.out.println(nombre + " alcanza el umbral del ejercicio.");
    }

    public BigDecimal getSueldo() {
        return sueldo;
    }
}
