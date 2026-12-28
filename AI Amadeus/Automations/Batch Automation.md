
## Que problema o mejor hay?

Muchos procesos de batch tiene errores muy comunes que se pueden automatizar, uno de los casos mas conocidos en Batch son los job ciclicos/cyclic jobs, los cuales en su mayoria tienen errores que con varios runs automaticos se recobran solos.

La solucion es crear un flujo principal mediante n8n para automatizar varios procesos, necesitariaos la API de control-m para control-m CLI y su automatizacon para acceder mejor a las funciones de control-m.

- Entra un IR desde SNOW, el flujo recibe la senal y lo autoasigna a alguien.
- busca el job por nombre o runid si hay varios con el mismo nombre
- define en que categoria esta el job,
  es ciclico, va hacia el area de ciclicos

Categorias:

XO/XI/XF transfer files IN/ON
ADDS/ADEP jobs
AzureDB jobs
Dummyjobs
OS jobs -> create, compress, handle, purge data, pipelines, etc
Cyclic jobs
SAP jobs
CRM jobs
DB backup
PushJobs
  

 pero aqui es donde esta la duda, porque los yclic jobs puede tener todas las categorias anteriores de jobs


Estoy haciendo un flujo, pero la idea es hacer un flowmap bastante preciso a como seria el preceso y me aydes con la idea.