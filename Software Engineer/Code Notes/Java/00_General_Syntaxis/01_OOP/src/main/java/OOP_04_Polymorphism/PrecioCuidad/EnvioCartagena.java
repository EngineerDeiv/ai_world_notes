package OOP_04_Polymorphism.PrecioCuidad;

public class EnvioCartagena implements PrecioCiudad {
    @Override
    public long obtenerFactorCiudad() {
        return 10000;
    }

    @Override
    public String obtenerCiudad() {
        return "CARTAGENA";
    }
}
