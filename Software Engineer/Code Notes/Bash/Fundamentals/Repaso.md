# Fundamentos de Bash

- **Variables.** Las variables suelen contener texto. Bash también admite arreglos y atributos como `declare -i` para aritmética entera. Usa `local` para acotar las variables de una función y `readonly` para impedir cambios.
- **Funciones.** Los argumentos llegan en parámetros posicionales como `$1`. `return` fija el estado de salida. Si la función entrega datos, puede escribirlos en la salida estándar.
- **Control de flujo.** `if` y `while` se guían por el estado de salida de un comando. Cero indica éxito. `case` compara patrones y `for` puede recorrer una lista de palabras.
- **Organización.** Agrupa operaciones en funciones. Cada función puede mantener estado local y definir un contrato con sus argumentos, salida y código de retorno.
- **Composición.** Una tubería conecta la salida estándar de un comando con la entrada estándar del siguiente. Cada etapa puede transformar datos y también producir efectos, según el comando.
- **Errores.** Comprueba el estado de las operaciones que pueden fallar. En una tubería, `pipefail` permite detectar el fallo de una etapa aunque la última termine con éxito.

[Manual de Bash](https://tiswww.case.edu/php/chet/bash/bashref.html)
