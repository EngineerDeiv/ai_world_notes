# APEK · Núcleo adaptativo de ejecución para agentes de inteligencia artificial

**Propuesta de tesis de Brandon Gonzalez** · Ingeniería en Inteligencia Artificial · Universidad EAN  
**Borrador conceptual** · 22 de diciembre de 2026 · Nombre provisional: *Adaptive Polyglot Execution Kernel*

> Quiero que un agente pueda pedir el mismo resultado de siempre y que, por debajo, un núcleo elija cómo obtenerlo según la tarea, los datos y los recursos disponibles. La prueba decisiva será medir si el tiempo que ahorra esa elección supera el coste de tomarla.

## 1. Presentación de mi idea

Mi punto de partida es la operación de procesos por lotes. Un planificador conoce las dependencias de un trabajo, verifica qué recursos necesita y decide cuándo puede iniciarlo. Quiero llevar esa idea al interior de una aplicación de IA y añadir una decisión más. Si existen varias maneras válidas de ejecutar la misma operación, ¿cuál conviene usar en este momento?

Me inspira la función de un núcleo de sistema operativo. Propongo construir un núcleo de software que se ejecute como una aplicación sobre Linux. Linux seguirá administrando dispositivos, memoria virtual y tiempo de CPU. APEK administrará tareas de agentes, dependencias, presupuestos de ejecución, selección de implementaciones y recuperación del trabajo.

El agente conservará la responsabilidad de interpretar el objetivo y decidir qué acción necesita. El núcleo podrá elegir una implementación autorizada, el nivel de paralelismo y el momento de ejecución. Cambiar de motor nunca le dará permiso para cambiar el objetivo, utilizar otra herramienta con mayores privilegios o enviar datos a un destino distinto.

### La analogía de los cuatro carros

Imagino cuatro carros de la misma marca. Primero registro cómo se comporta cada uno con su motor original. Después repito los mismos recorridos con un sistema que puede seleccionar el motor según las condiciones. Para atribuir una mejora a ese sistema tengo que probar también cada motor fijo compatible en los mismos recorridos.

| En la analogía | En el experimento |
|---|---|
| Carro | Agente con una versión y un contrato definidos |
| Recorrido | Misma secuencia de tareas, entradas y dependencias |
| Pendiente, tráfico y carga | Volumen de datos, presión de memoria y contención de CPU |
| Motor | Implementación concreta de una operación |
| Sistema adaptativo | Política que elige la implementación y limita el paralelismo |
| Llegar al destino | Entregar un resultado válido y conservar los efectos esperados |
| Tiempo y consumo | Latencia de extremo a extremo, memoria máxima y tiempo de CPU |

La visión a largo plazo incluye cálculo matemático, procesamiento de archivos, aprendizaje automático, redes neuronales e inferencia con modelos de lenguaje. Cada capacidad se incorporará mediante un contrato verificable.

## 2. ¿Qué problema actual hay?

Una elección fija puede funcionar bien para un lote pequeño y resultar costosa al aumentar el volumen o al competir con otros trabajos. El mismo agente puede pasar de esperar una respuesta de red a transformar miles de vectores. En cada fase cambia el recurso que limita su rendimiento.

| Síntoma que investigaría | Posible causa | Evidencia que permitiría distinguirla |
|---|---|---|
| Una tarea tarda más con varios agentes activos | Espera en cola o exceso de hilos | Separar espera y ejecución, contar hilos y registrar uso de CPU |
| La memoria aumenta con el lote | Copias, buffers temporales o retención | Medir el pico y la memoria restante tras repetir lotes iguales |
| Un cálculo más rápido empeora el tiempo total | Conversión de formato o comunicación entre procesos | Cronometrar desde la solicitud hasta la entrega |
| Se repite una acción tras reiniciar | El proceso falló después de actuar y antes de confirmar | Contrastar el registro de la tarea con el recibo del destino |

Estos síntomas son escenarios de prueba. Un consumo alto de memoria por sí solo no demuestra una fuga.

### Antecedentes y pregunta abierta

AIOS estudia la separación entre agentes y servicios de gestión de recursos [1]. StarPU permite definir varias implementaciones de una tarea y planificar su ejecución en hardware heterogéneo [2]. Estos antecedentes obligan a precisar qué se pretende evaluar.

Tampoco basta con identificar el lenguaje de la aplicación. NumPy puede delegar una multiplicación matricial en una biblioteca BLAS optimizada [3]. Los hilos virtuales de Java 21 permiten atender muchas operaciones que pasan tiempo esperando, pero no aceleran por sí solos un cálculo individual [4].

**Pregunta de investigación.** En una máquina Linux con CPU compartida, ¿en qué condiciones una política adaptativa reduce la latencia p95 de tareas de agentes frente a la mejor implementación fija por operación y a una política de reglas, manteniendo la calidad, los límites de memoria y el comportamiento observable?

El percentil 95 (p95) es el tiempo dentro del cual termina el 95 % de las solicitudes medidas. También se informarán errores y tiempos de espera agotados para evitar que descartar trabajos lentos aparente una mejora.

## 3. ¿Qué soluciona mi propuesta?

Propongo centralizar la selección de implementaciones para que cada agente pueda aprovechar los motores disponibles sin incorporar lógica de planificación propia. La interfaz externa seguirá estable. Una integración inicial conectará cada agente al núcleo.

| Necesidad | Respuesta propuesta | Cómo comprobarla |
|---|---|---|
| Adaptarse a cargas cambiantes | Elegir entre implementaciones compatibles con datos del momento | Comparar políticas bajo las mismas cargas |
| Evitar saturación | Compartir un presupuesto de CPU y memoria entre trabajos | Observar colas, rechazos, latencia y consumo bajo presión |
| Conservar el comportamiento | Definir tipos, precisión, errores, orden y efectos permitidos | Ejecutar la misma batería de pruebas para cada motor |
| Recuperarse de interrupciones | Guardar avances y reconciliar acciones pendientes | Interrumpir el proceso y verificar resultados y duplicados |
| Explicar decisiones | Registrar candidatos, motivos de descarte, coste previsto y coste real | Reconstruir una decisión desde su identificador |

**Hipótesis.** Si la implementación más conveniente cambia con el tamaño del lote y la carga del equipo, una política que observe ambas variables podría reducir la latencia total. Si siempre gana el mismo motor o decidir cuesta más que el ahorro, una configuración fija será preferible. Identificar ese límite también sería un resultado útil.

## 4. Planteamiento de la solución

### 4.1. Arquitectura y responsabilidades

Propongo un monolito modular para la lógica del núcleo y una arquitectura hexagonal para las integraciones. Los puertos describen qué puede solicitar el núcleo. Los adaptadores traducen esos contratos a cada biblioteca o proceso. Los motores podrán ejecutarse dentro del proceso o en trabajadores externos según sus necesidades de aislamiento.

| Componente | Responsabilidad |
|---|---|
| API de ejecución | Recibir solicitudes, devolver resultados y permitir consultar o cancelar tareas |
| Analizador y control de acceso | Validar operación, dependencias, permisos, tamaños y plazo |
| Registro de motores | Declarar versiones, operaciones, formatos, límites y estado de salud |
| Monitor de recursos | Medir CPU, memoria disponible, ocupación de trabajadores y colas |
| Motor de decisión | Filtrar candidatos y estimar el coste total de los que quedan |
| Planificador | Reservar capacidad y despachar únicamente tareas listas |
| Gestor de ejecución y memoria | Invocar el adaptador, controlar buffers y liberar recursos |
| Persistencia y telemetría | Guardar avances, resultados, métricas y motivos de decisión |

El lenguaje del núcleo queda abierto. Rust es candidato para procesamiento nativo, Python y NumPy para operaciones numéricas, Java 21 para cargas concurrentes con espera y Go para trabajadores de red. Ninguno tendrá prioridad por su nombre. Un hilo es un recurso de ejecución dentro de una implementación, no un motor intercambiable.

### 4.2. Ejemplo de extremo a extremo

Un agente de diagnóstico recibe un incidente sintético y pide buscar los cinco registros históricos más similares. Los vectores ya existen. El agente mantiene su modelo, su objetivo y sus permisos.

1. La petición incluye la referencia a los vectores, el tipo de datos, la métrica de similitud, el límite de memoria y la regla para resolver empates.
2. El núcleo comprueba si las versiones NumPy y Rust aceptan esos datos y producen resultados compatibles. Si la norma de un vector es cero, ambas deberán aplicar la misma regla acordada.
3. Si los datos ya están en memoria del trabajador Python, el selector incluye el coste de trasladarlos a Rust. Una ejecución nativa más rápida podría perder esa ventaja durante la copia.
4. El planificador reserva CPU y memoria. Si divide el lote, combina los candidatos de cada bloque con la misma regla de orden global.
5. El núcleo valida los identificadores y las puntuaciones, guarda el resultado y devuelve al agente los cinco registros en el formato habitual.

La primera versión recibirá operaciones registradas. Convertir automáticamente un programa arbitrario de Python a Rust queda fuera del contrato.

### 4.3. Selección y aprendizaje

Para una tarea secuencial, el tiempo estimado será la suma de análisis y decisión, espera, traslado de entrada, cálculo, validación y devolución. En ramas paralelas se medirá el tiempo real transcurrido hasta reunir los resultados, evitando sumar intervalos simultáneos.

Primero se descartan motores sin permiso, capacidad o compatibilidad. Después se elige la opción con menor tiempo previsto entre las admisibles. Si no hay capacidad temporal, se espera hasta el plazo. Si ninguna implementación es compatible, se devuelve un error explícito.

| Etapa | Política | Propósito |
|---|---|---|
| Referencia | Motor original y mejor motor fijo por operación | Medir cuánto se gana al cambiar la implementación |
| Reglas | Umbrales de tamaño y carga ajustados en validación | Medir cuánto aporta una decisión sencilla |
| ML | Regresión del tiempo total por candidato | Evaluar si aprender del historial mejora las reglas |

El modelo utilizará solo información disponible al decidir, como operación, dimensiones, ubicación de datos, motor, paralelismo, memoria libre y cola. El tiempo observado al terminar será la etiqueta. Se ejecutarán alternativas compatibles en laboratorio para conocer también el coste de las opciones que el selector habría descartado.

Se separarán entrenamiento, validación y prueba por sesiones y familias de entradas. Las repeticiones del mismo lote quedarán juntas. Se congelarán modelos, umbrales y referencias antes de la prueba final. El error absoluto medio medirá la predicción. La latencia real y el coste de elegir mal determinarán si conviene desplegarla.

## 5. Alcances

### 5.1. Prototipo propuesto para la tesis

El primer experimento será local, sobre Linux y CPU, con un adaptador Python/NumPy y otro Rust. Comenzará con dos operaciones comparables, normalización de vectores por fila y búsqueda de los vecinos más similares por coseno. Se utilizarán datos sintéticos con semillas registradas. Este recorte permite aislar el coste de selección antes de sumar una GPU o más lenguajes.

Los cuatro agentes experimentales compartirán las mismas operaciones mediante entradas distintas. Así se podrá comparar cada agente consigo mismo y evitar que el lenguaje quede confundido con la dificultad del trabajo.

| Agente propuesto | Recorrido reproducible |
|---|---|
| Diagnóstico batch | Buscar incidentes sintéticos similares a uno nuevo |
| Clasificación de correo | Comparar mensajes simulados con ejemplos de categorías |
| Revisión de cambios | Recuperar fragmentos de código sintético relacionados con un cambio |
| Control de respaldos | Comparar perfiles de ejecuciones simuladas con patrones históricos |

Se usarán vectores precalculados para aislar el experimento. Se reportará por separado la duración de cada operación y del flujo completo. Los resultados de esta fase solo permitirán concluir sobre esas cargas y el hardware probado.

### 5.2. Protocolo y entregables

1. Registrar CPU, RAM, sistema operativo, versiones, biblioteca BLAS, límites de hilos, semillas y configuración de cada motor.
2. Elegir en un piloto tamaños de lote, niveles de concurrencia y repeticiones. Fijarlos antes de evaluar, junto con tolerancias numéricas, límites de memoria y umbral mínimo de mejora útil.
3. Reproducir las mismas entradas con cada política. Alternar el orden, separar arranque en frío de ejecución en caliente y mantener el mismo presupuesto de recursos.
4. Publicar p50, p95, trabajos válidos por segundo, memoria máxima del conjunto de procesos, tiempo de CPU, errores y variabilidad entre sesiones. Reportar por agente y escenario.
5. Entregar código, contratos, adaptadores, generador de datos, pruebas de compatibilidad, trazas anonimizadas, informe reproducible y evidencia de recuperación y reversión.

### 5.3. Evolución posterior y límites

Con evidencia favorable se podrán incorporar Java, Go, aceleradores, redes neuronales en Rust, inferencia con modelos reales y ejecución distribuida. Cada motor requerirá pruebas de equivalencia propias. Mantener una red neuronal o un modelo distinto podría cambiar la calidad y exigiría otro experimento.

Quedan fuera de la primera fase reemplazar Linux, reconstruir NumPy completo, entrenar un modelo de lenguaje, intervenir sistemas empresariales o garantizar mejoras universales. La novedad científica y la aceptación académica siguen pendientes de revisión.

## 6. Requerimientos funcionales

Los siguientes requisitos describen el prototipo propuesto. Cada prueba indica qué evidencia permitiría aceptar la función.

| ID | El núcleo deberá… | Prueba de aceptación |
|---|---|---|
| RF-01 | Recibir solicitudes identificables con operación, versión, datos, restricciones y permisos. | Aceptar una entrada válida y rechazar una dimensión incompatible antes del despacho. |
| RF-02 | Registrar y desactivar motores indicando sus capacidades. | Desactivar Rust y comprobar que desaparece de los candidatos sin modificar el agente. |
| RF-03 | Filtrar motores por compatibilidad, autorización, salud y recursos. | Un motor más rápido sin permiso queda excluido y se registra el motivo. |
| RF-04 | Admitir selección fija, por reglas y por predicción. | Reproducir la misma solicitud con las tres políticas y registrar la versión de cada decisión. |
| RF-05 | Planificar dependencias y limitar el trabajo simultáneo. | Ejecutar dos ramas independientes y bloquear su combinación hasta que ambas terminen. |
| RF-06 | Gestionar la propiedad y liberación de buffers. | Cancelar una tarea y comprobar que libera sus reservas al terminar el uso del buffer. |
| RF-07 | Validar resultados y traducir errores al contrato común. | Comparar salidas, orden, empates, vectores nulos y errores en ambos motores. |
| RF-08 | Guardar puntos de control y recuperar tareas interrumpidas. | Reiniciar el núcleo tras confirmar un bloque y completar los pendientes sin duplicar resultados. |
| RF-09 | Aplicar plazos, cancelación y reintentos limitados. | Simular un fallo persistente y comprobar que termina al alcanzar el límite configurado. |
| RF-10 | Registrar cada decisión y su resultado medido. | Reconstruir candidatos, descarte, selección y tiempos a partir del identificador de tarea. |
| RF-11 | Volver a una política fija autorizada cuando falle el predictor. | Deshabilitar el modelo y validar la ruta de respaldo sin ampliar permisos. |
| RF-12 | Exportar ejecuciones reproducibles para evaluación y entrenamiento. | Repetir una sesión con su configuración y comprobar la identidad del conjunto de entradas. |

## 7. Requerimientos no funcionales

Los objetivos cuantitativos de rendimiento se fijarán con el piloto. Los criterios de seguridad y corrección serán obligatorios aunque el sistema sea más rápido.

| ID     | Atributo               | Criterio de verificación                                                                                                                                                 |
| ------ | ---------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| RNF-01 | Compatibilidad         | Conservar esquema, identificadores, errores y orden acordado. Comparar valores flotantes con tolerancias absoluta y relativa definidas por operación.                    |
| RNF-02 | Latencia               | Medir desde recepción hasta respuesta, incluido el selector. Declarar ventaja solo si supera el margen predefinido frente a las referencias en los escenarios indicados. |
| RNF-03 | Eficiencia             | Respetar presupuestos de memoria y paralelismo. Medir el conjunto completo de procesos y documentar cualquier exceso.                                                    |
| RNF-04 | Fiabilidad             | En pruebas de caída, conservar resultados confirmados y evitar efectos duplicados. Ante un resultado externo incierto, detener y reconciliar.                            |
| RNF-05 | Seguridad y privacidad | Ejecutar con privilegios mínimos. Ninguna prueba de acceso denegado debe llegar a un trabajador. Excluir credenciales y contenido de entradas de las trazas.             |
| RNF-06 | Observabilidad         | Correlacionar toda solicitud con su estado final, motor, política, tiempos por etapa y causa de fallo o descarte.                                                        |
| RNF-07 | Extensibilidad         | Incorporar un adaptador de prueba mediante el contrato y el registro, sin cambiar el código de los agentes.                                                              |
| RNF-08 | Reproducibilidad       | Conservar versiones, semillas, particiones y configuración. Un tercero deberá poder ejecutar las pruebas y comparar distribuciones.                                      |
| RNF-09 | Reversibilidad         | Desactivar la política adaptativa y volver a la estable sin perder tareas confirmadas ni cambiar la API.                                                                 |

**Criterio de despliegue futuro.** Probar primero con tráfico reproducido y efectos externos simulados. Si se cumplen los criterios, comparar en paralelo sin permitir acciones duplicadas y luego habilitar una fracción controlada de solicitudes. Ante divergencias funcionales, violaciones de permisos o regresiones que superen los límites acordados, detener el despliegue, volver a la política estable y revisar las trazas.

## 8. Propuesta de diagramas de flujo — Flowmaps

Los diagramas están escritos en Mermaid. Cada uno responde a una pregunta diferente sobre el diseño.

### 8.1. ¿Cómo se conectan los agentes con el núcleo?

```mermaid
flowchart TD
    A["Agentes de diagnóstico, correo, código y respaldos"] --> B["API estable"]
    subgraph K["APEK en espacio de usuario"]
        B --> C["Validación de contrato y permisos"]
        C --> D["Selector de implementación"]
        E["Recursos y colas"] --> D
        F["Registro de capacidades"] --> D
        D --> G["Planificador de tareas"]
        G --> H["Puerto de ejecución"]
    end
    H --> I["Python y NumPy"]
    H --> J["Rust nativo"]
    H -.-> L["Extensiones futuras de Java y Go"]
    I --> M["Validar y confirmar resultado"]
    J --> M
    L --> M
    M --> N["Respuesta al agente"]
    M --> O["Historial de ejecución"]
    O -.-> D
```

### 8.2. ¿Cómo se decide dónde ejecutar una tarea?

```mermaid
flowchart TD
    A["Recibir tarea"] --> B{"¿Contrato y permisos válidos?"}
    B -->|No| C["Rechazar y registrar motivo"]
    B -->|Sí| D["Filtrar motores compatibles y autorizados"]
    D --> E{"¿Hay candidatos?"}
    E -->|No| C
    E -->|Sí| F{"¿Hay capacidad disponible?"}
    F -->|No| G{"¿Queda tiempo?"}
    G -->|No| H["Finalizar por plazo agotado"]
    G -->|Sí| I["Esperar evento de capacidad o vencimiento"]
    I --> J{"¿Plazo vigente?"}
    J -->|No| H
    J -->|Sí| D
    F -->|Sí| K["Aplicar política y estimar coste total"]
    K --> L["Reservar recursos y ejecutar"]
    L --> M{"¿Resultado válido?"}
    M -->|Sí| N["Confirmar, liberar y responder"]
    M -->|No| O["Liberar y evaluar recuperación"]
```

### 8.3. ¿Cómo se combinan paralelismo y recuperación?

```mermaid
flowchart TD
    A["Dividir lote en bloques identificados"] --> B["Procesar bloque A"]
    A --> C["Procesar bloque B"]
    B --> D["Guardar resultado A"]
    C --> E{"¿Bloque B confirmado?"}
    E -->|Sí| F["Recuperar resultado B"]
    E -->|No| G["Consultar estado persistido y efectos"]
    G --> H{"¿Repetición segura y dentro del presupuesto?"}
    H -->|Sí| C
    H -->|No| I["Detener y solicitar revisión"]
    D --> J["Esperar ambos resultados confirmados"]
    F --> J
    J --> K["Combinar en orden determinista"]
    K --> L["Validar y confirmar una sola salida"]
```

La espera por ambos bloques exige dos confirmaciones distintas. Si uno termina en fallo definitivo, el coordinador cancela la espera y comunica el error. Un reinicio recupera estados y resultados guardados, no la memoria completa de un hilo.

### 8.4. ¿Cómo se comprueba si la adaptación aporta valor?

```mermaid
flowchart TD
    A["Preparar sesiones y separar datos"] --> B["Entrenar predictor y ajustar reglas"]
    B --> C["Congelar políticas y criterios"]
    C --> D["Reproducir las mismas cargas de prueba"]
    D --> E["Motor original"]
    D --> F["Mejor motor fijo por operación"]
    D --> G["Reglas adaptativas"]
    D --> H["Selector con ML"]
    E --> I["Comparar resultados y efectos"]
    F --> I
    G --> I
    H --> I
    I --> J{"¿Hay equivalencia funcional?"}
    J -->|No| K["Documentar divergencias y descartar la ruta afectada"]
    J -->|Sí| L["Comparar latencia, memoria, errores y coste de decisión"]
    L --> M["Identificar cuándo conviene cada política"]
```

---

**Fuentes primarias y alcance de la verificación**

Verified on 2026-12-22. Los antecedentes fundamentan las distinciones técnicas. La arquitectura, los requisitos y el protocolo son propuestas de diseño pendientes de implementación y evaluación.

1. [OFFICIAL] Mei y colaboradores. *AIOS: LLM Agent Operating System*. Publicado el 25 de marzo de 2024, revisión v5 del 12 de agosto de 2025. Gestión de recursos y servicios compartidos para agentes. https://arxiv.org/abs/2403.16971
2. [OFFICIAL] Inria y colaboradores. *StarPU*. Fecha de actualización no indicada. Planificación heterogénea e implementaciones CPU/GPU. https://starpu.gitlabpages.inria.fr/
3. [OFFICIAL] NumPy. *numpy.matmul*. Manual 2.2, fecha de actualización no indicada. Uso de BLAS cuando es posible. https://numpy.org/doc/2.2/reference/generated/numpy.matmul.html
4. [OFFICIAL] Oracle. *Virtual Threads*. Java SE 21, fecha de actualización no indicada. Concurrencia, espera de E/S y rendimiento por solicitud. https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html
