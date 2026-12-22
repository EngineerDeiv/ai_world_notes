package OOP_04_Polymorphism.PrecioCuidad;

public class EnvioBogota implements PrecioCiudad {
    @Override
    public long obtenerFactorCiudad() {
        return 10000;
    }

    @Override
    public String obtenerCiudad() {
        return "BOGOTA";
    }
}
