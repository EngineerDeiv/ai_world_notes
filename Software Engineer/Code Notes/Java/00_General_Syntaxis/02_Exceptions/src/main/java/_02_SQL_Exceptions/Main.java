package _02_SQL_Exceptions;

import java.io.Console;
import java.nio.CharBuffer;
import java.sql.SQLException;
import java.util.Arrays;

public class Main {

    private static final int MAX_INTENTOS = 3;

    public static void main(String[] args) {
        Console consola = System.console();
        if (consola == null) {
            System.err.println("Ejecuta el ejemplo JDBC en una terminal interactiva para ocultar la contraseña.");
            return;
        }

        Login login = new Login();
        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            String correo = consola.readLine("Correo electrónico: ");
            if (correo == null) {
                return;
            }
            char[] contrasena = consola.readPassword("Contraseña: ");
            if (contrasena == null) {
                return;
            }
            try {
                if (login.validateLogin(correo.strip(), CharBuffer.wrap(contrasena))) {
                    consola.printf("Acceso correcto.%n");
                    return;
                }
                consola.printf("Correo electrónico o contraseña incorrectos.%n");
            } catch (SQLException error) {
                System.err.println("No se pudo validar el acceso. Revisa la configuración y la conexión JDBC.");
                return;
            } finally {
                Arrays.fill(contrasena, '\0');
            }
        }
        consola.printf("Se alcanzó el máximo de intentos de este ejercicio.%n");
    }
}
