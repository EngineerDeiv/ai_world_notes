# Fundamentos de Java

- **Variables y tipos.** El tipo de una variable se comprueba al compilar. `int` almacena un entero de 32 bits y `double` usa punto flotante binario. Una variable de tipo referencia puede apuntar a un objeto.
- **Funciones y métodos.** Java copia el valor del argumento, incluida la referencia a un objeto. Un método puede modificar un objeto compartido. Reasignar el parámetro cambia solo su copia local.
- **Control de flujo.** `if` exige una condición booleana. `do-while` evalúa la condición después de ejecutar el cuerpo. En `switch`, `case … ->` ejecuta una sola alternativa y `case …:` puede continuar al caso siguiente.
- **Objetos.** Usa campos privados y métodos que preserven las reglas del objeto. Una interfaz define un contrato y la composición permite combinar implementaciones.
- **Estilo funcional e inmutabilidad.** Una lambda puede implementar una interfaz funcional. `filter` prepara una transformación que se ejecuta al consumir el flujo. `final` fija el valor de la variable, incluso cuando el objeto referenciado sigue siendo mutable.
- **Errores.** Captura o declara las excepciones comprobadas. Usa `try` con recursos para cerrar objetos que implementan `AutoCloseable`.

[Especificación del lenguaje](https://docs.oracle.com/javase/specs/jls/se21/html/index.html), [Ejemplo de composición](../00_General_Syntaxis/01_OOP/src/main/java/OOP_04_Polymorphism/classMain/Envio.java)
