# Ejercicios de errores en Java

- Compila con `mvn compile` y ejecuta la calculadora con `java -cp target/classes _00_General_Exceptions.Calculadora_en_Java`. Usa punto decimal.
- Para el ejemplo de JDBC, configura `NOTES_DB_URL`, `NOTES_DB_USER` y `NOTES_DB_PASSWORD` en el entorno y ejecuta `mvn compile exec:java -Dexec.mainClass=_02_SQL_Exceptions.Main` en una terminal interactiva.
- Usa registros de prueba con un correo único en `usuarios.emailUsuario`. `contrasenaUsuario` debe contener el hash hexadecimal de 96 caracteres que genera `Pbkdf2PasswordEncoder.encode` con la configuración de `Login`. Si tienes registros de la versión anterior con contraseñas en texto plano, prepara o restablece las cuentas de prueba con hashes antes de ejecutar el ejemplo.
