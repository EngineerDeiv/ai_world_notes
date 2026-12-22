package _02_SQL_Exceptions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm;

public class Login {

    private static final Pbkdf2PasswordEncoder PASSWORD_ENCODER = new Pbkdf2PasswordEncoder(
            "", 16, 600_000, SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256
    );
    private static final Pattern HASH_FORMAT = Pattern.compile("[0-9a-fA-F]{96}");

    public boolean validateLogin(String username, CharSequence password) throws SQLException {
        String query = "SELECT contrasenaUsuario FROM usuarios WHERE emailUsuario = ?";
        String hash;
        try (Connection connection = db_conection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return false;
                }
                hash = result.getString(1);
                if (result.next()) {
                    throw new SQLException("Hay más de un registro para el mismo correo.");
                }
            }
        }
        if (hash == null || !HASH_FORMAT.matcher(hash).matches()) {
            throw new SQLException("La contraseña almacenada tiene un formato incompatible.");
        }
        // La verificación del hash ocurre después de liberar la conexión.
        return PASSWORD_ENCODER.matches(password, hash);
    }
}
