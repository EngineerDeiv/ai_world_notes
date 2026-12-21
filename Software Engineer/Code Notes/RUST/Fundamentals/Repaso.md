# Fundamentos de Rust

- **Variables y tipos.** El tipo se comprueba al compilar y suele inferirse. `let` crea un enlace inmutable por defecto. `let mut` permite reasignarlo.
- **Funciones y propiedad.** Recibir un valor de tipo `Copy` lo copia. Otros valores se mueven al pasarlos por valor. `&T` y `&mut T` permiten prestar el acceso de forma compartida o exclusiva, respectivamente.
- **Control de flujo.** `if` exige un booleano. `for` recorre un iterable. `match` exige cubrir todos los casos y devuelve un valor cuando se usa como expresión.
- **Estado y comportamiento.** Usa `struct` y `enum` para modelar datos. Declara métodos con `impl`, expresa contratos de comportamiento con `trait` y combina tipos mediante composición.
- **Estilo funcional.** Un cierre puede capturar valores de su entorno. Operaciones como `map` y `filter` sobre iteradores son perezosas y producen resultados al consumir el iterador.
- **Errores.** Devuelve `Result<T, E>` para un fallo recuperable y usa `?` para propagarlo en una función con retorno compatible.

[El libro de Rust](https://doc.rust-lang.org/book/)
