# Fundamentos de ensamblador

- **Datos y representación.** Los valores ocupan registros o memoria. Su ancho e interpretación dependen de la instrucción. Una etiqueta puede identificar la ubicación de un dato.
- **Rutinas.** La convención de llamada determina cómo entregar argumentos y resultados, qué registros se preservan y cómo se usa la pila. Indica la arquitectura y la ABI de cada ejemplo.
- **Control de flujo.** Usa etiquetas, comparaciones y saltos. En x86-64, `cmp` actualiza indicadores que un salto condicional puede consultar. El bucle repite un bloque mediante un salto a una etiqueta anterior.
- **Estado y composición.** Una estructura se representa mediante un bloque de memoria con campos en desplazamientos conocidos. Las rutinas que operan sobre ese bloque pueden exponer un contrato común.
- **Cálculo e inmutabilidad.** Una rutina puede calcular un resultado a partir de sus entradas y devolverlo sin escribir estado compartido. Emplea datos de solo lectura cuando el formato y la plataforma lo permiten.
- **Errores.** Define cómo distinguir un resultado correcto de un fallo. Al llamar a otra rutina, comprueba su indicador de error y libera los recursos según el contrato de la plataforma.

[Manual de Intel](https://www.intel.com/content/www/us/en/developer/articles/technical/intel-sdm.html), [ABI System V para x86-64](https://gitlab.com/x86-psABIs/x86-64-ABI)
