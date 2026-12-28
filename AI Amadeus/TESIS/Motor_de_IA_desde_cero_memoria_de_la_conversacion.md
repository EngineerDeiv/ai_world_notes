# Un motor de IA desde cero para agentes y bots

**Memoria de la conversación con Brandon Gonzalez** · 25 de diciembre de 2026

> mi idea es hacer un motor desde 0 compatible con diferentes AI agents, bots, etc.

Esta es la forma en que Brandon resumió su idea al corregir los borradores anteriores. Quiere explorar cómo construir un motor que distintas aplicaciones puedan usar para ejecutar trabajo de inteligencia artificial. Le interesa tanto lo que el motor podría calcular por sí mismo como la manera de aprovechar los recursos disponibles.

**Para quien retome la conversación.** Este texto recoge ideas en evolución. Las citas en bloque son fragmentos literales de Brandon. El resto es una síntesis. Se distingue entre lo que él planteó, lo que se aclaró durante el intercambio y lo que sugirió el asistente. La conversación no establece un tema de tesis definitivo ni una especificación aprobada.

## 1. La idea, paso a paso

### 1.1. El punto de partida fue cómo diseñar mejor el software

Brandon empezó cuestionando cuánto pesa dominar un lenguaje concreto frente a comprender los problemas que se repiten en diferentes sistemas. Le interesaba aprender a reconocer cuándo una decisión de diseño afecta al uso de memoria, cuánto trabajo realiza el procesador o cuánto tarda una aplicación en completar una tarea.

Usó dos ejemplos para explicar su preocupación. Un proceso que se esperaba que tardara 10 segundos termina en 30. Una aplicación utiliza 500 MB cuando se pensaba que podría funcionar con 50 MB o menos. Eran ejemplos para discutir por qué ocurre esa diferencia. No procedían de pruebas de un motor ya construido.

En ese contexto habló de algoritmos, patrones de diseño, principios SOLID, resiliencia, programación orientada a objetos y programación funcional. También quería entender qué problemas aparecen en aplicaciones, sistemas embebidos, servidores y servicios de plataforma e IA, y qué resuelve cada arquitectura.

### 1.2. ¿Cuánto más se puede aprovechar el hardware disponible?

Al estudiar procesos paralelos, persistencia y latencia, Brandon se preguntó cómo respondería el hardware al crecimiento de las cargas de IA. Planteó la posibilidad de que Rust, C, C++, Java y Go adquirieran mayor protagonismo en diferentes partes de esos sistemas.

La inquietud que quedó fue cuánto podría mejorar el procesamiento si el software aprovechara de otra manera la CPU, sus hilos y la memoria. La futura insuficiencia del hardware y la evolución del mercado de lenguajes eran conjeturas de la conversación.

### 1.3. La primera exploración fue NumPy, Java y Rust

El ejemplo inicial era imaginar una biblioteca como NumPy con una interfaz en Java y un motor de cálculo en Rust. Brandon se preguntó si Java podría «interpretar» las órdenes mientras Rust ejecutaba las operaciones, y si sería posible conectar Python y modelos existentes mediante adaptadores.

En esa etapa mencionó la arquitectura hexagonal como una posibilidad para separar responsabilidades. Más adelante amplió la idea a otros motores y aplicaciones. La recreación completa de NumPy, el uso obligatorio de Java y la elección de una arquitectura hexagonal quedaron como posibilidades discutidas.

### 1.4. El dibujo del Core

Brandon dibujó un Core en el centro y escribió a su alrededor Python, Java y sus hilos, Go y Rust nativo. Al explicar el dibujo, habló de elegir un motor o un hilo de acuerdo con la tarea, y de comprobar si ciertos cálculos podían mejorar con una implementación en Rust.

El siguiente mapa reconstruye las relaciones visibles en el boceto. Las líneas indican conexiones que Brandon imaginó. No fijan el sentido de una llamada, una jerarquía de procesos ni un protocolo de comunicación.

```mermaid
flowchart LR
    PY["Python y sus bibliotecas"] --- C["Core"]
    JA["Java y sus hilos"] --- C
    C --- RS["Rust nativo"]
    C --- GO["Go"]
```

La idea detrás del dibujo se entiende con dos preguntas. ¿Qué necesita hacer el agente? Y, si hay distintas maneras de hacerlo, ¿cuál conviene usar en las condiciones actuales?

### 1.5. La referencia al kernel de Linux

Brandon mencionó a Linus Torvalds y la creación de Linux para explicar su interés por un núcleo propio que coordinara otras capacidades. Durante la conversación usó las palabras *kernel*, *núcleo*, *core*, *motor* y *orquestador* mientras buscaba cómo expresar la idea.

Después precisó que hablaba de la ejecución interna de los sistemas de IA. La plataforma donde se alojaran era otra cuestión. También dejó abierta la posibilidad de investigar un kernel especializado para IA. El significado y el alcance de esa posibilidad quedaron por precisar.

### 1.6. El cambio más importante fue distinguir el motor del scheduler

> yo creo que nos estamos confundiendo, mi idea es no solo tener un scheduler que administre bien las tareas sino hacer un motor de IAs, por eso un multi core que tiene sub cores o nodos.

Brandon corrigió aquí una interpretación del asistente que reducía la propuesta a repartir trabajos entre tecnologías existentes. En su planteamiento, el motor también podría **hacer cálculos y ejecutar algoritmos propios**. La planificación sería una de sus funciones.

Al hablar de un *multi core* con *subcores* o nodos, imaginó partes del motor capaces de colaborar o trabajar en paralelo. La conversación aclaró la diferencia entre esas partes lógicas del software y los núcleos físicos que aporta el procesador. Quedó abierta la pregunta de cómo representar cada parte en código.

### 1.7. Qué tipos de trabajo imaginó

Brandon describió un rango amplio de tareas, desde operaciones matemáticas sencillas hasta procesos de mayor complejidad. En distintos momentos mencionó:

- Cálculos matemáticos que aprovechen las CPU disponibles.
- Aprendizaje automático (*machine learning*) y aprendizaje profundo (*deep learning*).
- Redes neuronales, incluida la posibilidad de implementarlas directamente en Rust.
- Modelos de lenguaje de gran escala, conocidos como LLM.
- Procesos de toma de decisiones.
- Incorporación de más adaptadores, motores y mecanismos de ejecución con el tiempo.

Son ejemplos del horizonte que estaba explorando. No se acordó que cada elemento requiera su propio módulo ni que deba estar disponible en una primera implementación.

### 1.8. Qué significaba que fuera adaptable

En el texto que Brandon compartió se hablaba de seleccionar estrategias según la naturaleza de la tarea, las condiciones del entorno, los recursos disponibles y el comportamiento histórico del sistema. También se habló de aprender de la experiencia de ejecuciones anteriores.

En la conversación se distinguieron varias preguntas que pueden tener respuestas diferentes:

| Pregunta | Idea que se estaba explorando |
|---|---|
| ¿Qué distintas implementaciones podrían realizar una operación? | Polimorfismo |
| ¿Cómo podrían colaborar componentes escritos en distintos lenguajes? | Interoperabilidad |
| ¿Qué partes del trabajo podrían avanzar simultáneamente? | Paralelismo |
| ¿Cuándo convendría cambiar la manera de ejecutar? | Adaptabilidad |
| ¿Qué estado o conocimiento tendría sentido conservar entre ejecuciones? | Persistencia |
| ¿Cómo se incorporarían nuevas capacidades sin rehacer todo el motor? | Modularidad y extensibilidad |

El interés por usar el historial deja abierta la forma de aprovecharlo. La propuesta concreta de entrenar un modelo de regresión para predecir tiempos surgió del asistente.

### 1.9. Rust, el motor de órdenes y el hardware

> la idea es tener un motor de órdenes o orquestador que sea super rápido, ese lo quiero hacer con Rust y quiero que se comunique con el kernel y hardware

Brandon expresó su intención de desarrollar el motor desde cero en Rust. También imaginó que los otros motores podrían comunicarse con el sistema operativo y aprovechar características del hardware.

Mencionó el ensamblador como una posibilidad si en algún momento necesitaba mayor control sobre una operación. Él mismo aclaró que estaba pensando en voz alta. Quedó por investigar qué control sería útil y en qué circunstancias compensaría bajar a ese nivel.

### 1.10. Compatibilidad con diferentes agentes y bots

> donde cualquier agente podria adapdarse y usar el motor.

El objetivo expresado es que distintos agentes, bots y otros sistemas puedan aprovechar el motor. En su ejemplo de producción, Brandon quería explorar si se podría cambiar la forma interna de ejecutar el trabajo conservando las responsabilidades, las interfaces y el comportamiento que esperan quienes utilizan cada agente.

La palabra *compatible* deja una cuestión técnica pendiente. Para cada agente habrá que saber qué parte de su procesamiento permite conectar a un motor externo. La conversación no estableció que todos los agentes existentes puedan hacerlo, ni cuánto habría que modificar para integrarlos.

### 1.11. La analogía de los cuatro carros

Brandon imaginó cuatro carros de la misma marca con motores diferentes. Cada uno funciona bajo determinadas circunstancias. Primero observaría cómo se comporta cada carro con su motor original. Después probaría el motor adaptativo que imagina desarrollar, manteniendo las condiciones de la comparación.

| En la analogía de Brandon | En la idea aplicada a IA |
|---|---|
| Los cuatro carros | Diferentes agentes |
| El motor de cada carro | Su mecanismo original de ejecución |
| El recorrido y sus condiciones | Las tareas y circunstancias bajo las que trabaja el agente |
| El motor que se quiere probar | El motor adaptativo desarrollado desde cero |
| El comportamiento observado | Rendimiento, eficiencia, estabilidad y consumo de recursos |

La pregunta es qué cambia **para cada agente** cuando realiza el mismo trabajo de otra manera. El número cuatro pertenece al ejemplo. No se definieron cuatro agentes concretos ni un tamaño obligatorio para el estudio.

## 2. Lo que se quería investigar y lo que apareció en la conversación

### 2.1. Las preguntas de Brandon

1. ¿Hay empresas, proyectos de software o grupos de investigación que ya hayan construido o estudiado algo parecido?
2. ¿Qué es lo más cercano que funciona en producción? ¿Qué experiencia se conoce en empresas pequeñas?
3. ¿Qué sucede al pasar de 10.000 a 10 millones de peticiones por minuto? ¿Qué significa una petición en cada caso?
4. ¿Qué dificultades siguen apareciendo en el rendimiento, la ejecución de hilos en CPU, el uso de recursos y las fugas de memoria?
5. ¿Cómo conectan los motores sus distintas capacidades y cómo se puede representar esa relación con diagramas?
6. ¿Qué parte de este conjunto de ideas podría tener valor como investigación académica?

El intervalo de tráfico surgió como referencia para buscar casos existentes. No se estableció como una capacidad que el futuro motor deba alcanzar.

### 2.2. Conceptos que se aclararon durante el intercambio

**Lenguaje, biblioteca y motor.** El ejemplo de NumPy ayudó a distinguir el lenguaje con el que se solicita una operación de la implementación que la ejecuta. Si el cálculo ya utiliza una biblioteca matemática optimizada, comparar solamente Python con Rust puede ocultar dónde se gasta el tiempo. Se habló de considerar algoritmos, tipos de datos y movimiento de memoria.

**Motor, hilo y procesador.** Elegir una manera de calcular, decidir cuántos trabajadores usar y disponer de núcleos físicos son cuestiones relacionadas, pero distintas. En Java 21 se discutieron los hilos virtuales para operaciones con mucha espera. En Go se mencionaron las goroutines. Para los cálculos intensivos quedó abierta la comparación de implementaciones bajo la misma carga.

**Persistencia, estados y latencia.** Se distinguió entre un proceso que sigue activo, una tarea que espera y un trabajo que puede reanudarse tras una interrupción. También se aclaró que la latencia mide cuánto tarda una operación. La palabra *persistencia* necesita concretarse para saber si se habla de mantener un motor activo, conservar su historial, recuperar una tarea o de varias de estas cosas.

**Uso de memoria y fugas.** El ejemplo de 500 MB frente a 50 MB llevó a hablar de copias innecesarias, datos temporales, memoria reservada, fragmentación y referencias que se conservan demasiado tiempo. Una lectura alta de memoria por sí sola no permite identificar la causa. También se revisó que pueden producirse fugas en Rust.

**Cálculo y movimiento de datos.** Se discutió que un cálculo más rápido puede acabar tardando más si primero hay que convertir o trasladar los datos. De ahí surgieron las conversaciones sobre memoria compartida, reutilización de buffers, vistas de arreglos y *zero-copy*. El intercambio dejó abierta la elección de un mecanismo concreto.

**Operaciones por separado o en conjunto.** Para explicar la fusión de operaciones se utilizó la expresión `(a * b) + c`. Una implementación puede guardar todo el producto intermedio antes de sumar. Otra puede consumirlo por bloques. El ejemplo sirvió para discutir si el motor podría aprovechar la relación entre operaciones y cuánto supondría guardar menos datos temporales.

**Control del hardware.** Se distinguieron las instrucciones que ejecuta la CPU, las llamadas al sistema operativo y las interfaces de los controladores de dispositivos. El ensamblador permite especificar instrucciones de bajo nivel, pero por sí solo no concede los permisos del kernel. También se mencionaron SIMD e intrínsecos específicos de CPU como opciones de estudio.

### 2.3. Antecedentes que se mencionaron

Esta lista conserva las pistas que aparecieron en la conversación y los borradores. La agrupación responde a qué interesaba comparar. No es una clasificación de productos, una elección de dependencias ni una revisión sistemática del estado del arte.

| Tema conversado | Referencias mencionadas | Qué se quería entender |
|---|---|---|
| Cálculo numérico | NumPy, BLAS, LAPACK, ndarray | Representación de datos, algoritmos y ejecución nativa |
| IA en Rust | Burn, Candle | Cómo se implementan tensores, redes y operaciones en Rust |
| Integración entre lenguajes | PyO3, rust-numpy, JNI, Java FFM, cgo, Lance, Polars | Cómo ofrecer distintas interfaces y cuánto cuesta cruzar entre entornos |
| Operaciones y dispositivos | ONNX Runtime, StarPU | Cómo determinar qué implementación puede hacerse cargo de una operación |
| Ejecución de modelos | NVIDIA Triton, Ray Serve | Concurrencia, procesamiento por lotes y composición de modelos |
| Optimización | OpenXLA, Ansor | Fusión de operaciones y selección de programas de cálculo |
| Predicciones y latencia | Clipper, Clockwork | Selección adaptativa y comportamiento de los tiempos de respuesta |
| Agentes y contexto | AIOS, MemGPT, LangGraph | Gestión de agentes, persistencia y memoria de contexto |
| Uso de memoria | Rust, PyTorch | Ciclos de referencias, retención y diagnóstico |
| Acceso al hardware | Rust `std::arch`, ensamblador y Linux UIO | Diferencias entre instrucciones de CPU y acceso a dispositivos |

En particular, el asistente presentó Clipper, Ansor y Clockwork al ampliar la revisión. Son referencias sugeridas para leer, no proyectos que Brandon haya elegido como base.

### 2.4. Qué se encontró sobre producción y qué sigue sin respuesta

En la búsqueda anterior se comentaron tres casos. Speechify y Baseten describían **cerca de 1.000 solicitudes por segundo** para normalización de texto. El caso de Booking.com publicado por AWS hablaba de **hasta 250.000 solicitudes por segundo** de ranking de búsquedas. Uber comunicó en 2024 un pico de **10 millones de predicciones por segundo** para su plataforma Michelangelo.

Son cifras históricas citadas en aquella conversación. Cambian tanto la operación como la unidad observada. Un agente puede solicitar varias predicciones para completar una sola tarea. Tampoco se puede convertir un pico por segundo en tráfico sostenido durante un minuto sin más evidencia.

Quedaron abiertas dos preguntas especialmente importantes:

- ¿Existe una empresa pequeña que haya publicado resultados comparables para agentes completos, con información suficiente sobre el hardware, la carga y los recursos usados?
- ¿Existe un motor que reúna exactamente las capacidades que Brandon imagina? Para determinarlo habría que precisar cuáles se quieren comparar y revisar los antecedentes con esos criterios.

La conversación identificó proyectos relacionados. No estableció que el motor imaginado sea inédito, que ya esté resuelto en su totalidad ni que exista una ventaja de rendimiento demostrada.

## 3. Hacia dónde apuntaba la idea

### 3.1. El hilo que conecta las distintas versiones

Al principio se hablaba de cambiar el lenguaje de una biblioteca. Después surgió la posibilidad de elegir entre varias formas de ejecutar una tarea. La aclaración posterior fue que **el propio motor también podría producir el resultado**, mediante sus operaciones y algoritmos, y que un agente o un bot pudiera aprovechar esas capacidades.

Un ejemplo que recoge esa diferencia es el de una red neuronal en Rust. Para el asistente, en una etapa de la conversación, el problema consistía sobre todo en decidir a qué motor enviar una solicitud. Brandon amplió esa interpretación al plantear que la propia red y el procesamiento podrían formar parte del motor que quiere explorar.

El siguiente mapa reúne las ideas sin proponer una arquitectura de implementación. Las conexiones expresan temas relacionados. No prescriben componentes obligatorios ni el orden en que tendrían que ejecutarse.

```mermaid
flowchart TD
    A["Agentes de IA, bots y otros sistemas"] --- B["Motor propio desde cero"]
    B --- C["Capacidad de cálculo propia"]
    B --- D["Coordinación de órdenes"]
    B --- E["Adaptación a las circunstancias"]
    B --- F["Compatibilidad entre sistemas"]
    C --- G["Matemáticas, redes neuronales y otros procesos de IA"]
    D --- H["Subcores o nodos y trabajo en paralelo"]
    E --- I["Tarea, recursos, entorno e historial"]
    F --- J["Posibles adaptadores y otros motores"]
```

### 3.2. Qué surgió del asistente

Las ideas siguientes aparecieron en respuestas o borradores del asistente. Se conservan para poder rastrear su origen si más adelante resultan útiles. No representan decisiones de Brandon.

| Tema | Sugerencias que hizo el asistente |
|---|---|
| Nombre y títulos | APEK, AEE, APMCE y distintas formulaciones de títulos de tesis en español e inglés |
| Arquitectura | Un monolito modular en Linux, una API estable, un registro de motores, módulos separados de memoria y ejecución, y una capa de abstracción de hardware |
| Distribución de subcores | Dividir el motor en núcleos matemáticos, de ML, de redes, de lenguaje y de razonamiento con responsabilidades concretas |
| Algoritmos y prototipos | Producto punto, similitud por coseno, búsqueda de vecinos, normalización y una red de dos capas con ReLU |
| Adaptación | Reglas por umbral, una función de coste, modelos de regresión y comparación entre selección fija y aprendida |
| Cuatro agentes específicos | Diagnóstico batch, correo, revisión de cambios y respaldos como posibles cargas de laboratorio |
| Medición | Percentiles p50, p95 y p99, memoria máxima, tiempo de CPU, coste de decisión, calidad y tasa de trabajo útil |
| Pruebas y recuperación | Datos sintéticos, comparaciones adicionales, puntos de control, reintentos, ejecución en paralelo sin efectos externos, pruebas canarias y reversión |
| Plan de trabajo | Etapas, versiones, requisitos numerados, estructura de repositorio y perfiles de hardware |

En varios de estos temas hay una parte que sí vino de Brandon. Por ejemplo, **él propuso los cuatro carros**. El asistente fue quien les asignó cuatro aplicaciones específicas. **Él habló del historial**. El asistente fue quien propuso usar una regresión. **Él mencionó subcores**. El asistente fue quien organizó un diagrama con una cantidad concreta de módulos.

### 3.3. Qué falta precisar, si se decide continuar

- **Desde cero.** ¿Qué partes le gustaría escribir directamente a Brandon y en cuáles le interesaría utilizar bibliotecas externas?
- **Compatibilidad.** ¿Con qué agente o bot le gustaría explorar la idea y qué parte de su ejecución se podría conectar?
- **Subcores.** ¿Qué entiende Brandon por un nodo en este contexto y qué necesitaría compartir con los demás?
- **Adaptación.** ¿Qué debería cambiar según la carga y qué comportamiento tendría que conservarse siempre?
- **Rendimiento.** ¿En qué situación interesa priorizar el tiempo de respuesta, la cantidad de trabajo completado o el consumo de memoria?
- **Investigación.** Si decide llevar la idea a una tesis, ¿qué pregunta concreta le interesaría responder primero?

Estas preguntas registran espacios abiertos. Se pueden retomar por separado sin tener que resolverlas todas para seguir conversando.

## 4. Cierre y contexto para retomar la conversación

### 4.1. La posible relación con una tesis

Brandon preguntó si la idea tenía potencial como proyecto de investigación y pidió conservar lo hablado. Más adelante aclaró que estaba explorando posibilidades y que el asistente había presentado algunas interpretaciones como si él ya hubiera formulado su tesis y su justificación.

La distinción importa. Hay una idea que Brandon sabe describir, una dirección técnica que le interesa y varias preguntas por investigar. El título, el objetivo académico, la hipótesis, la metodología y el alcance de una eventual tesis siguen abiertos.

### 4.2. Resumen breve para otro agente

Brandon ha explorado la idea de construir desde cero en Rust un motor de inteligencia artificial compatible con diferentes agentes y bots. Le interesa que el motor tenga capacidad de cálculo propia y pueda reunir núcleos lógicos o nodos que colaboren, procesen trabajo en paralelo y se adapten a las circunstancias. Ha hablado de un motor de órdenes rápido, uso de CPU y memoria, integración con otros lenguajes y posible comunicación de bajo nivel con el hardware. Su ejemplo para estudiar el efecto del cambio son cuatro carros que se observan con su motor original y después con el motor imaginado, bajo condiciones comparables.

Al continuar, partir de lo que Brandon preguntó en cada mensaje. Distinguir una idea que está explorando de una elección que haya confirmado. Si se propone una arquitectura, una prueba o una explicación de por qué le interesaría, identificar de quién procede. Cuando falte una definición, dejarla abierta o preguntarle. Los documentos redactados por el asistente no sustituyen su confirmación.

### 4.3. Procedencia de las notas

La fuente principal son los mensajes de Brandon y su boceto manuscrito. Se revisaron también `APEK_propuesta_de_tesis.md` y `Motor_IA_Rust_contexto_de_investigacion.md` para recuperar lo que se había discutido y distinguirlo de las propuestas añadidas por el asistente. Esta síntesis recoge el contenido de la conversación, no es una transcripción literal ni una nueva investigación.

### 4.4. Lecturas mencionadas en la conversación

Los enlaces siguientes proceden de las consultas anteriores. Las fechas y versiones corresponden a las referencias registradas entonces. Se mantienen para localizar el material original, sin afirmar que se hayan vuelto a comprobar para esta recopilación.

**Cálculo, memoria y lenguajes**

- [OFFICIAL] **NumPy · numpy.matmul**. Fecha editorial no indicada. Manual 2.2, BLAS.  
  <https://numpy.org/doc/2.2/reference/generated/numpy.matmul.html>
- [OFFICIAL] **NumPy · Internal organization of NumPy arrays**. Fecha editorial no indicada. Manual 2.5, vistas y representación de memoria.  
  <https://numpy.org/doc/stable/dev/internals.html>
- [OFFICIAL] **The Burn Book · Backend and Device**. Fecha editorial no indicada. Tensores, dispositivos y backends Rust.  
  <https://burn.dev/books/burn/building-blocks/backend.html>
- [OFFICIAL] **Hugging Face · Candle**. Fecha editorial no indicada. Framework de ML escrito en Rust.  
  <https://github.com/huggingface/candle>
- [OFFICIAL] **Oracle · Virtual Threads**. Fecha editorial no indicada. Java SE 21, concurrencia con espera.  
  <https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html>
- [OFFICIAL] **The Rust Programming Language · Reference Cycles Can Leak Memory**. Fecha editorial no indicada. Propiedad y ciclos de referencias.  
  <https://doc.rust-lang.org/book/ch15-06-reference-cycles.html>
- [OFFICIAL] **Shi y DeVito · Understanding GPU Memory 2: Finding and Removing Reference Cycles**. 19 de diciembre de 2023, actualización mostrada del 14 de noviembre de 2024. Tensores y diagnóstico de retención.  
  <https://pytorch.org/blog/understanding-gpu-memory-2/>
- [OFFICIAL] **Lance · Repositorio del proyecto**. Fecha editorial no indicada. Integración entre lenguajes en procesamiento de datos.  
  <https://github.com/lance-format/lance>

**Ejecución, agentes y optimización**

- [OFFICIAL] **ONNX Runtime · Execution Providers**. Fecha editorial no indicada. Asignación de nodos y subgrafos.  
  <https://onnxruntime.ai/docs/execution-providers/>
- [OFFICIAL] **ONNX Runtime · Thread management**. Fecha editorial no indicada. Paralelismo y espera activa.  
  <https://onnxruntime.ai/docs/performance/tune-performance/threading.html>
- [OFFICIAL] **NVIDIA · Triton Architecture**. Fecha editorial no indicada. Servidor de inferencia, lotes y backends.  
  <https://docs.nvidia.com/deeplearning/triton-inference-server/user-guide/docs/user_guide/architecture.html>
- [OFFICIAL] **Inria y colaboradores · StarPU**. Fecha editorial no indicada. Implementaciones CPU/GPU y planificación.  
  <https://starpu.gitlabpages.inria.fr/>
- [OFFICIAL] **Ray · Deploy Compositions of Models**. Fecha editorial no indicada. Documentación consultada de Ray 2.61.0, composición.  
  <https://docs.ray.io/en/latest/serve/model-composition.html>
- [OFFICIAL] **OpenXLA · XLA: Optimizing Compiler for Machine Learning**. 23 de diciembre de 2026. Fusión de operaciones y reducción de temporales.  
  <https://openxla.org/xla/tf2xla>
- [OFFICIAL] **Mei et al. · AIOS: LLM Agent Operating System**. 25 de marzo de 2024, revisión v5 del 12 de agosto de 2025. Prepublicación sobre gestión de agentes.  
  <https://arxiv.org/abs/2403.16971>
- [OFFICIAL] **Crankshaw et al. · Clipper: A Low-Latency Online Prediction Serving System**. NSDI, marzo de 2017. Selección adaptativa, lotes y cuatro conjuntos de evaluación.  
  <https://www.usenix.org/conference/nsdi17/technical-sessions/presentation/crankshaw>
- [OFFICIAL] **Zheng et al. · Ansor: Generating High-Performance Tensor Programs for Deep Learning**. OSDI, noviembre de 2020. Búsqueda de programas y modelo de coste.  
  <https://www.usenix.org/conference/osdi20/presentation/zheng>
- [OFFICIAL] **Gujarati et al. · Serving DNNs like Clockwork: Performance Predictability from the Bottom Up**. OSDI, noviembre de 2020. Inferencia con trazas y objetivos de latencia.  
  <https://www.usenix.org/conference/osdi20/presentation/gujarati>

**CPU, ensamblador y Linux**

- [OFFICIAL] **Rust · std::arch**. Documentación consultada con compilación del 22 de diciembre de 2026. SIMD y detección de capacidades.  
  <https://doc.rust-lang.org/std/arch/index.html>
- [OFFICIAL] **The Rust Reference · Inline assembly**. Fecha editorial no indicada. Ensamblador integrado.  
  <https://doc.rust-lang.org/reference/inline-assembly.html>
- [OFFICIAL] **Linux Kernel · The Userspace I/O HOWTO**. Fecha editorial no indicada. Acceso mediado a dispositivos compatibles.  
  <https://docs.kernel.org/driver-api/uio-howto.html>

**Casos de producción mencionados**

- [OFFICIAL] **Baseten · How Speechify makes audio the default with real-time text-to-speech**. Fecha editorial no indicada. Normalización de texto.  
  <https://www.baseten.co/resources/customers/speechify-real-time-text-to-speech/>
- [OFFICIAL] **AWS · Innovating with ML at scale using Amazon EKS with Booking.com**. Fecha editorial no indicada. Ranking de búsqueda y solicitudes por segundo.  
  <https://aws.amazon.com/solutions/case-studies/booking-eks-case-study/>
- [OFFICIAL] **Uber · From Predictive to Generative – How Michelangelo Accelerates Uber’s AI Journey**. 2 de mayo de 2024. Predicciones en tiempo real y picos de plataforma.  
  <https://www.uber.com/dk/en/blog/from-predictive-to-generative-ai/>
