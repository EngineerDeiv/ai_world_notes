# Fundamentos de Python

- **Variables y tipos.** Los nombres se vinculan a objetos. El tipo pertenece al objeto. Las anotaciones permiten comprobar tipos con herramientas de análisis estático.
- **Funciones.** `def` define una función. Cada parámetro queda vinculado al objeto recibido. Mutar una lista puede afectar al llamador, mientras que reasignar el parámetro cambia el nombre local.
- **Control de flujo.** `if` evalúa la veracidad de un valor, `for` recorre un iterable y `while` repite mientras se cumpla una condición. Desde Python 3.10, `match` prueba un valor contra patrones.
- **Objetos.** Las clases agrupan estado y comportamiento. Compón objetos para delegar tareas y usa `_nombre` como convención de acceso interno.
- **Estilo funcional e inmutabilidad.** Pasa funciones como argumentos. Una comprensión de lista crea la colección de inmediato y una expresión generadora produce sus elementos bajo demanda. Una tupla conserva sus elementos, que pueden incluir objetos mutables.
- **Errores.** Usa `raise` para señalar un fallo, `except` para manejar excepciones concretas y `with` para gestionar recursos.

[Tutorial de Python](https://docs.python.org/3/tutorial/), [Paso de argumentos](https://docs.python.org/3/faq/programming.html#how-do-i-write-a-function-with-output-parameters-call-by-reference)
