# Fundamentos de C y C++

- **Variables y tipos.** Ambos lenguajes tienen tipado estático. El tamaño de tipos como `int` depende de la implementación. Usa un tipo de ancho fijo si el formato de los datos lo exige y la plataforma lo ofrece.
- **Funciones.** Los parámetros por valor reciben su propia copia, incluso si el valor es un puntero. En C usa punteros para modificar datos del llamador. C++ admite además parámetros de referencia, como `T&`, que actúan como alias.
- **Control de flujo.** Las condiciones admiten valores escalares convertibles a verdadero o falso. `do-while` ejecuta al menos una vuelta y un `case` puede continuar al siguiente si el flujo alcanza su etiqueta.
- **Encapsulación.** En C puedes ocultar los detalles de una estructura y exponer funciones que la operen. En C++ puedes usar clases con miembros privados, composición y métodos virtuales.
- **Estilo funcional e inmutabilidad.** C admite funciones como argumentos mediante punteros a función. C++ añade lambdas. Un puntero a `const` restringe los cambios a través de ese puntero. Otro alias puede conservar acceso de escritura.
- **Errores y recursos.** En C, comprueba el indicador de error de cada llamada y libera los recursos adquiridos. C++ permite devolver un resultado o lanzar una excepción. RAII vincula la liberación de recursos a la vida de un objeto.

[Borrador del estándar de C](https://www9.open-std.org/JTC1/SC22/WG14/www/docs/n3096.pdf), [Referencias en C++](https://learn.microsoft.com/en-us/cpp/cpp/references-cpp?view=msvc-170), [RAII](https://learn.microsoft.com/en-us/cpp/cpp/object-lifetime-and-resource-management-modern-cpp?view=msvc-170)
