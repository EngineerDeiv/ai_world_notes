---
title: Batch Auto-Remediation con n8n — Diseño v1 (PoC cyclic jobs)
created: 2026-12-22
status: borrador para revisar con el equipo
tags: [amadeus/batch, automatizacion, n8n, control-m, servicenow, cyclic-jobs]
diagramas: Batch_AutoRemediation_n8n_Flowmap.drawio (3 páginas) + PNG de cada página
---

# Batch Auto-Remediation con n8n — Diseño v1

> [!summary] En una frase
> **n8n orquesta, un worker Python decide con un catálogo de reglas versionado, Control-M Automation API da los hechos y ejecuta solo acciones permitidas, y SNOW + Teams llevan la trazabilidad y al humano.**
> El primer caso (PoC) son los **cyclic jobs**, porque la mayoría se recuperan solos en el siguiente ciclo y hoy igual consumen un IR completo del turno.

Diagramas (abrir en draw.io / diagrams.net):
- Página 1 · Flujo principal (carriles horizontales SNOW · n8n · Worker · Control-M · Teams, fases F0–F10)
- Página 2 · Área Cíclicos (la lógica exacta de «se recuperó / esperar / 1 rerun / escalar»)
- Página 3 · Modelo del caso (por qué «cíclico» no es una categoría más)

---

## 1. Problema y objetivo

- Muchos IR de Batch son repetitivos y siguen el mismo guion: abrir IR → buscar el job → leer output → esperar o relanzar → work note → cerrar. Eso es *toil*: trabajo manual, repetitivo y que crece con el volumen.
- Los **cyclic jobs** son el mejor punto de entrada: Control-M programa el siguiente ciclo aunque el run anterior termine NOTOK, salvo que exista una acción On-Do «Stop Cyclic». Muchos IR se resuelven solos con el siguiente run.
- Encaja con la misión PNS «Be cost-efficient (automate manual tasks)» y con la propuesta de montar un **n8n self-hosted** como plataforma low-code del equipo (primer caso de uso: recoger información de jobs fallidos, resumir y notificar por Teams).

**Objetivos medibles (PoC):** bajar el MTTR de IR cíclicos, % de IR cerrados con evidencia automática, **cero** acciones incorrectas en Control-M.

---

## 2. La decisión clave: un job es un vector, no una categoría

Tu duda («un cyclic job puede ser de cualquiera de las otras categorías») se resuelve separando **4 ejes**. Cada eje decide una cosa distinta:

| Eje | Pregunta | Fuente | Decide |
|---|---|---|---|
| **Patrón** | ¿cuándo corre? cíclico / no cíclico | campo `cyclic` de la API + definición (`Rerun Every`, ventana, Max reruns) | la **estrategia**: esperar el siguiente ciclo vs. rerun controlado vs. escalar |
| **Tecnología** | ¿qué ejecuta? XO/XI/XF · ADDS/ADEP · AzureDB · DB backup · OS · SAP · Dummy · Push | tipo de job + nombre (XO/XI/XF = file transfer) + host | el **diagnóstico**: qué output/log leer, qué regex, qué es «éxito» |
| **Dominio** | ¿de quién es? CRM, código de aplicación… | `application`, folder, JobDoc | el **escalado**: a qué equipo va el PI |
| **Firma** | ¿por qué falló? nomatch, srcfile, timeout, auth, Wait Host, late… | texto del IR + output/log | la **acción**: qué regla del catálogo aplica |

Consecuencia para el flujo: **«Cyclic» no es una rama del switch de tecnologías; es un modificador.** Primero se clasifica el caso en los 4 ejes; luego el *patrón* manda el caso al **Área Cíclicos** o a las **reglas no cíclicas**, y dentro de cada una la *tecnología* y la *firma* eligen la regla.

> [!example] Casos reales de hoy
> - `MASTER CRMXOACO73 5hjtg - srcfile - 127.0.0.1CRM` → Dominio = CRM · Tecnología = XO · Firma = srcfile · Patrón = lo dice la API · prefijo MASTER → guardrail: lo lleva un humano.
> - `PAPKINDDQHD-[353sg], nodeid APKPRDPK1INV has ended notok` → el **orderId 353sg viene en el IR** → jobId exacto, aunque existan varios jobs con el mismo nombre.

---

## 3. Arquitectura

```mermaid
flowchart LR
  SNOW[("ServiceNow<br>IR")] -- "poll c/2 min o webhook" --> N8N["n8n<br>orquestador"]
  N8N -- "HTTP + API key" --> W["Worker Python<br>parse · clasificar · decidir"]
  W -- "x-api-key" --> CTM["Control-M<br>Automation API"]
  W --> DB[("Postgres<br>locks · auditoría · KPIs")]
  W -.-> R[["Catálogo de reglas<br>YAML en Git"]]
  N8N -- "work notes / resolver / reasignar" --> SNOW
  N8N -- "avisos · aprobaciones" --> T["Teams<br>Operador BCF"]
```

| Componente | Rol | Regla de diseño |
|---|---|---|
| **n8n** | triggers, sub-workflows, esperas, reintentos, notificaciones | **sin lógica de negocio en nodos IF**: n8n solo orquesta |
| **Worker Python** (contenedor) | parsear IR, resolver jobId, llamar Control-M, clasificar, decidir, ejecutar acciones | cada paso es un endpoint independiente (`/resolve`, `/enrich`, `/decide`, `/act`, `/verify`) |
| **Catálogo de reglas** | tabla de decisión versionada (YAML en Git) | cambios por PR con revisión de 2 personas |
| **Postgres** | lock por IR y por jobId, auditoría de cada decisión, KPIs | todo lo que hace el flujo queda registrado |
| **Hosting** | cluster OpenShift de pruebas (pendiente con el equipo OpenShift); acciones primero contra Control-M DEV/UAT | — |

---

## 4. Flujo principal F0–F10 (página 1)

| Fase | Qué pasa | Detalle técnico | Sale con |
|---|---|---|---|
| **F0 Entrada** | n8n detecta IR nuevos del grupo BCF | PoC: *Schedule Trigger* c/2 min contra la Table API de SNOW (filtro grupo + estado New + `sys_updated_on` > marca). Producción: Business Rule / Flow Designer → Webhook. **Lock por número de IR** (si ya está en proceso → fin) | 1 ejecución por IR |
| **F1 Dueño** | asignar el IR a una persona del turno | roster follow-the-sun (Manila · Erding · Kiev · Bogotá) → `assigned_to`, `state = In Progress`, work note «tomado por automatización»; aviso en Teams | IR con dueño humano |
| **F2 Identificar** | sacar el job exacto | regex sobre el IR → jobname, orderId, host, token de error, MASTER; luego escalera de resolución (§5) | `jobId = <server>:<orderId>` o pregunta al humano |
| **F3 Enriquecer** | traer todos los hechos | en paralelo: status, definición (`job::get`), output del run fallido, log, `waitingInfo`, vecindario (predecesores), estadísticas | caso JSON completo |
| **F4 Clasificar** | 4 ejes | patrón · tecnología · dominio · firma | caso clasificado |
| **F5 Guardrails** | frenos duros antes de decidir | MASTER, blast radius, DB/backup, JobDoc sin permiso de rerun, límite de acciones, ventana de cambio (§10) | pasa / **E** |
| **F6 Decidir** | aplicar política | cíclico → página 2; no cíclico → reglas por tecnología + firma. Resultado: `action`, `policy_id`, `autonomy` | auto · aprobación · **C** · **E** |
| **F7 Actuar** | ejecutar solo lo permitido | lock por jobId, anotación con el nº de IR, solo acciones de la allow-list; si `autonomy = L2` primero aprobación en Teams (Wait «On Webhook Call») | acción ejecutada |
| **F8 Verificar** | ¿funcionó? | Wait (intervalo + buffer) → status + output del último run → criterio de éxito por tecnología; reintentos con presupuesto | **C** o **E** |
| **F9 Cerrar / Escalar** | **C**: work notes con evidencia + resolver + aviso · **E**: reasignar + PI al equipo dueño (JobDoc) + @mención con resumen | — | IR cerrado o en manos correctas |
| **F10 Aprender** | auditoría + KPIs; revisión semanal de firmas desconocidas → nuevas reglas | «see one, do one, automate one» | catálogo crece con datos |

---

## 5. Identificación del job (F2)

Formatos de IR vistos en el canal del equipo (dic-2026):

| Formato | Ejemplo real | Extrae |
|---|---|---|
| `<JOB>-[<orderId>], nodeid <HOST> has ended notok` | `PAPKINDDQHD-[353sg], nodeid APKPRDPK1INV …` | job, orderId, host |
| `<JOB>-[<orderId>] on host <HOST> has not started yet` | `PREVADMBSPFMD9GD-[34e53] on host REVPRDPK3GMD …` | job, orderId, host, **late** |
| `<JOB> <orderId> - <token> - <endpoint>` | `PCPSXOAMPOPS 2x0lm - nomatch - 10.59.137.9:6022` | job, orderId, token (`nomatch`, `srcfile`…) |
| prefijo `MASTER` | `MASTER CRMXOACO73 5hjtg - srcfile - …` | flag MASTER |

```python
import re
IR_PATTERNS = [
    ("ended_notok", re.compile(r"^(?P<master>MASTER\s+)?(?P<job>[A-Z0-9_#@$]+)-\[(?P<order>[0-9a-z]{5})\],\s*nodeid\s+(?P<host>\S+)\s+has ended notok", re.I)),
    ("late",        re.compile(r"^(?P<master>MASTER\s+)?(?P<job>[A-Z0-9_#@$]+)-\[(?P<order>[0-9a-z]{5})\]\s+on host\s+(?P<host>\S+)\s+has not started yet", re.I)),
    ("transfer",    re.compile(r"^(?P<master>MASTER\s+)?(?P<job>[A-Z0-9_#@$]+)\s+(?P<order>[0-9a-z]{5})\s+-\s+(?P<token>[a-z_]+)\s+-\s+(?P<endpoint>\S+)", re.I)),
]
def parse_ir(short_description: str) -> dict:
    text = re.sub(r"^IR\s+\d+\s+\[[^\]]+\]:\s*", "", short_description.strip())
    for kind, rx in IR_PATTERNS:
        m = rx.search(text)
        if m:
            d = {k: v for k, v in m.groupdict().items() if v}
            d.update(kind=kind, master=bool(m.group("master")))
            return d
    return {"kind": "unknown", "raw": text}
```
*(Probado contra los 5 IR reales de la tabla: extrae job, orderId, host/token y MASTER correctamente.)*

**Escalera de resolución** (nunca actuar sobre 0 ni sobre >1 candidatos):
1. Hay orderId → `GET /run/jobs/status?jobname=<JOB>` y quedarse con el `jobId` que termina en `:<orderId>` (la API no acepta comodines en `jobid`, por eso se filtra en el worker).
2. Sin orderId → jobname + host + `status=Ended Not OK` + `orderDateFrom` de hoy/ayer → si queda 1, listo.
3. Varios → el de `endTime` más cercano a la apertura del IR (tolerancia propuesta: 10 min).
4. Sigue ambiguo → card en Teams con los candidatos; el operador elige.

---

## 6. Área Cíclicos (página 2) — reglas exactas

Entrada: `jobId`, `r_f` (número del run que falló = `numberOfRuns` al abrir el IR), definición (`Rerun Every/Units/From`, ventana, Max reruns, On-Do Stop Cyclic), tecnología, firma, JobDoc.

```python
def area_ciclicos(case, ctm):
    st = ctm.status(case.job_id)                          # GET /run/job/{id}/status
    if st.number_of_runs > case.r_f:                      # hubo runs después del fallido
        out = ctm.output(case.job_id, run_no=st.number_of_runs)
        if exito(case.tecnologia, out):                   # criterio por tecnología (§8)
            if cubre_trabajo_perdido(case, out):
                return CERRAR("CYC-01 auto-recuperado", evidencia=out)
            return ESCALAR("CYC-02 run OK pero falta recuperar lo perdido (order date / reenvío)")
    if sigue_ciclando(st, case.definicion):               # no held, sin Stop Cyclic, dentro de ventana
        if case.firma.tipo == "persistente" or case.fallos_seguidos >= 3:
            return ESCALAR("CYC-03 firma persistente")
        presupuesto = {"transitoria": 2, "desconocida": 1}[case.firma.tipo]
        if case.ciclos_esperados < presupuesto:
            return ESPERAR(hasta=eta_siguiente_ciclo(case.definicion, ctm.statistics(case.job_id)))  # CYC-04
        return ESCALAR("CYC-05 presupuesto de espera agotado")
    if case.jobdoc.rerun_permitido and case.firma.tipo == "transitoria":
        return PROPONER("rerun", policy="CYC-06")         # pasa por Decisión / aprobación (L2)
    return ESCALAR("CYC-07 paró de ciclar y no hay permiso de rerun")
```

Notas de diseño:
- **Se decide con el output del último run, no solo con `status`.** Validar en el PoC qué `status` muestra un cíclico *entre* ciclos en nuestra versión de Control-M.
- `eta_siguiente_ciclo` = intervalo de la definición (desde Start o End del run) + duración media (`job:statistics::get`) + buffer (propuesto 5 min). En n8n: Wait «At Specified Time» con la hora que devuelve el worker. **Nunca esperar más allá del fin de ventana del job.**
- «Cubre el trabajo perdido» importa: un run posterior OK no siempre reenvía lo que el run fallido debía mover (por eso existe CYC-02).

---

## 7. Catálogo de reglas (tabla de decisión)

```yaml
# rules/catalog.yaml — versionado en Git; cambios por PR con 2 revisores
version: 1
defaults:
  modo: sombra            # sombra | aprobacion | auto
  max_acciones_por_job_por_ir: 1
guardrails:               # se evalúan primero; cualquiera que dispare gana
  - id: G-01
    cuando: {ir.master: true}
    entonces: escalar                      # MASTER = incidente mayor → humano
  - id: G-02
    cuando: {blast_radius.mismo_host_30min: ">=5"}
    entonces: escalar_master               # probable agente/host, no el job (ver caso MUCCT4P)
  - id: G-03
    cuando: {tecnologia: [AzureDB, DB_backup]}
    entonces: escalar                      # DB nunca en automático: contacto DBA
  - id: G-04
    cuando: {jobdoc.rerun_permitido: false}
    entonces: sin_accion                   # «sin instrucciones = no tocar»
  - id: G-05
    cuando: {job.resolucion: ambigua}
    entonces: preguntar_humano
reglas:
  - id: CYC-01
    cuando: {patron: ciclico, run_posterior_ok: true, cubre_trabajo: true}
    entonces: {accion: cerrar_con_evidencia, autonomia: L3}
  - id: CYC-04
    cuando: {patron: ciclico, sigue_ciclando: true, firma.tipo: [transitoria, desconocida]}
    entonces: {accion: esperar_siguiente_ciclo, presupuesto: {transitoria: 2, desconocida: 1}}
  - id: XO-NOMATCH-01
    cuando: {tecnologia: XO, firma: nomatch, jobdoc.vacio_es_ok: true}
    entonces: {accion: set_ok_y_cerrar, autonomia: L2}
  - id: XO-SRCFILE-01
    cuando: {tecnologia: [XO, XI, XF], firma: srcfile}
    entonces: {accion: revisar_predecesor, luego: escalar_si_upstream_ok}
  - id: WAITHOST-01
    cuando: {status: "Wait Host"}
    entonces: {accion: escalar, a: "Control-M / infraestructura", nota: "agente o host, no el job"}
  - id: LATE-01
    cuando: {ir.tipo: late}
    entonces: {accion: waiting_info_y_predecesores, luego: escalar_al_dueno_del_job_bloqueante}
```

---

## 8. Tecnologías: detección, diagnóstico y acción por defecto

> [!warning] A validar con el equipo
> Las firmas y criterios de esta tabla son el punto de partida; cada uno se confirma con casos reales antes de pasar a automático.

| Tecnología | Cómo detectarla | Dónde mirar | Éxito / firmas típicas | Acción por defecto (PoC) |
|---|---|---|---|---|
| **XO / XI / XF** | nombre con XO/XI/XF (convención Batch) + tipo de job file transfer | output del run | éxito: `File transfer status: Ended OK`, `Total transferred files`, `Job executed successfully`; firmas: `nomatch`, `srcfile`, conexión, autenticación | cíclico: esperar ciclo · no cíclico: proponer rerun (L2) si el JobDoc lo permite |
| **ADDS / ADEP** | application / folder / host | output + logs de aDDS | estado de entrega | escalar con evidencia (PoC) |
| **AzureDB · DB backup** | host / application de BD | output + log | — | **nunca automático** (contacto DBA) |
| **OS** (create, compress, purge, pipelines) | tipo Command / Script | output + log | código de salida, «No such file», disco | L2 si el JobDoc permite rerun |
| **SAP** | tipo / application | output | confirmar qué significa «SAP» aquí (plugin SAP de Control-M vs. jobs ligados a Service Access Points) | escalar (PoC) |
| **Dummy** | tipo Dummy | `waitingInfo` | no ejecuta nada: casi siempre condiciones / espera | diagnóstico de predecesores |
| **Push** | por definir | — | — | escalar (PoC) |
| **CRM** | **dominio**, no tecnología (puede ser XO, OS…) | JobDoc | — | define a quién va el PI |

---

## 9. Control-M Automation API — llamadas del flujo

Autenticación: header `x-api-key: <token>` (tokens con roles y fecha de expiración; el primero se crea en Control-M Web). CLI y REST ejecutan lo mismo con distinta sintaxis.

| Paso | CLI | REST | Para qué |
|---|---|---|---|
| Buscar candidatos | `ctm run jobs:status::get -s "jobname=X&orderDateFrom=YYMMDD"` | `GET /run/jobs/status?jobname=…` | jobId, `cyclic`, `numberOfRuns`, status, host, folder, application (límite por defecto 1000) |
| Estado | `ctm run job:status::get <jobId>` | `GET /run/job/{jobId}/status` | re-chequeos |
| Definición | `ctm run job::get <jobId>` | `GET /run/job/{jobId}/get` | Rerun Every, Max reruns, On-Do |
| Output | `ctm run job:output::get <jobId> [runNo]` | `GET /run/job/{jobId}/output?runNo=N` | evidencia (solo runs del día actual) |
| Log | `ctm run job:log::get <jobId>` | `GET /run/job/{jobId}/log` | eventos del job |
| Por qué espera | `ctm run job::waitingInfo <jobId>` | `GET /run/job/{jobId}/waitingInfo` | condiciones, recursos, host |
| Vecindario | `ctm run jobs:status::get -s "neighborhood&jobid=<id>&depth=1&direction=predecessor"` | idem | ¿falló algo aguas arriba? |
| Estadísticas | `ctm run job:statistics::get <jobId>` | `GET /run/job/{jobId}/statistics` | duración media → ETA del ciclo |
| **Acciones PoC** | `job::rerun`, `job::setToOk`, `job::free` | `POST /run/job/{jobId}/rerun` … | `rerun` respeta las restricciones del job |
| **Fuera del PoC** | `runNow` (ignora restricciones), `kill`, `delete`, `modify`, `bypass`, `setToNotOk` | — | no se usan |

Permisos: las acciones requieren autorización «Active» con filtro de jobs y acciones habilitadas → pedir al equipo Control-M un **usuario/rol de servicio** limitado a los folders BCF y a esas 3 acciones. Si las anotaciones están habilitadas, cada acción lleva el **nº de IR** como justificación.

---

## 10. Estructura en n8n

| WF | Nombre | Trigger | Hace |
|---|---|---|---|
| WF-00 | `ir-intake` | Schedule (2 min) / Webhook | lee IR nuevos, lock, llama WF-10 por IR |
| WF-10 | `ir-triage` | Execute Sub-workflow Trigger | dueño de turno, PATCH en SNOW, aviso en Teams |
| WF-20 | `job-resolve` | sub-workflow | worker `/resolve` (+ card si hay ambigüedad) |
| WF-30 | `job-enrich` | sub-workflow | worker `/enrich` (llamadas Control-M en paralelo) |
| WF-40 | `decide` | sub-workflow | worker `/decide` → `{action, policy_id, autonomy, wait_until}` |
| WF-50 | `act-verify` | sub-workflow | aprobación (Wait «On Webhook Call» con `$execution.resumeUrl` + «Limit Wait Time») → `/act` → Wait → `/verify` |
| WF-60 | `close-escalate` | sub-workflow | **C**: work notes + resolver · **E**: reasignar + PI + @mención |
| WF-99 | `error-handler` | **Error Trigger** | work note «la automatización falló, manejo manual» + alerta Teams + **E** |

Ajustes: todos los WF con *Error workflow* = WF-99; sub-workflows con «This workflow can be called by» restringido; credenciales (SNOW, Control-M, Teams) solo en el almacén de credenciales de n8n; el Error workflow notifica por un canal distinto al principal.

**Contrato del caso (JSON que viaja entre pasos):**
```json
{
  "ir": {"number": "40121171", "sys_id": "…", "opened_at": "…", "master": false, "kind": "ended_notok"},
  "parsed": {"job": "PAPKINDDQHD", "order": "353sg", "host": "APKPRDPK1INV", "token": null},
  "job": {"job_id": "<server>:353sg", "folder": "…", "application": "…", "type": "…",
          "status": "Ended Not OK", "cyclic": true, "number_of_runs": 4, "held": false},
  "definicion": {"rerun_every": "…", "from": "End", "max_reruns": "…", "stop_cyclic_on_notok": false},
  "clasificacion": {"patron": "ciclico", "tecnologia": "OS", "dominio": "APK", "firma": {"id": "…", "tipo": "transitoria"}},
  "guardrails": {"ok": true, "blast_radius_mismo_host_30min": 1},
  "decision": {"action": "esperar_siguiente_ciclo", "policy_id": "CYC-04", "autonomy": "L3", "wait_until": "…"},
  "intentos": [], "evidencia": []
}
```

---

## 11. Guardrails (no negociables)

1. **Allow-list, no deny-list**: solo se actúa sobre pares (tecnología, firma) que estén en el catálogo; lo demás va a humano.
2. **Idempotencia y locks**: 1 ejecución por IR; 1 acción a la vez por jobId.
3. **Nunca actuar sobre un conjunto vacío o ambiguo** (0 o >1 jobs candidatos → humano).
4. **Blast radius antes de actuar**: si fallan ≥ N jobs en el mismo host/agente, es infraestructura → MASTER, sin reruns individuales (como en los incidentes con el agente de MUCCT4P).
5. **JobDoc manda**: sin «can be rerun» explícito → no se relanza. DB/backup nunca en automático.
6. **Límites**: máx. 1 acción por job por IR, N acciones por hora en total, **circuit breaker** si la automatización falla X veces seguidas.
7. **Kill switch** global y por tecnología; **modo sombra** por defecto.
8. **Mínimo privilegio**: token de servicio con rol limitado y expiración; sin `runNow`, `kill`, `delete`.
9. **Trazabilidad**: cada decisión con `policy_id` + evidencia en work notes y en Postgres; anotación con nº de IR en Control-M.
10. **Humano en el bucle** para todo lo que tenga impacto en cliente o prefijo MASTER.
11. **Cambios del catálogo por PR** con revisión; probar acciones primero en Control-M DEV/UAT.
12. **El propio flujo es monitoreado** (Error Trigger → canal distinto + E).

---

## 12. Niveles de autonomía y plan del PoC

| Nivel | Qué hace el flujo | Pasa al siguiente cuando (propuesto) |
|---|---|---|
| **L0 Notificar** | detecta IR, resuelve job, avisa en Teams | parser y resolución correctos en ≥ 30 IR |
| **L1 Diagnosticar** | work note con evidencia + recomendación | operador de acuerdo con la recomendación en ≥ 90 % de los casos durante 2 semanas |
| **L2 Aprobar** | ejecuta solo tras «Aprobar» en Teams | 0 acciones incorrectas en 2 semanas |
| **L3 Auto (allow-list)** | CYC-01 (cerrar con evidencia) y esperas; reruns de firmas transitorias aprobadas | revisión mensual de KPIs |
| **L4 Ampliar** | nuevas tecnologías (XO no cíclicos, OS…) | regla nueva entra en L1 y sube igual |

**Alcance PoC sugerido:** cyclic jobs de tecnología **XO/XI/XF** (las firmas son claras y el output es explícito), en **L0–L1 en PRD** (solo lectura) y acciones **solo en DEV/UAT** hasta tener permisos y aprobación.

---

## 13. KPIs

- % de IR cíclicos cerrados por CYC-01 con evidencia.
- MTTA / MTTR antes vs. después (por tecnología).
- Precisión: acciones correctas / acciones ejecutadas (objetivo: 100 %).
- % de escalados con resumen útil (👍/👎 del operador en la card).
- Firmas desconocidas por semana (debería bajar).
- Fallos del propio flujo (ejecuciones de WF-99).

---

## 14. Preguntas abiertas / dependencias

- [ ] **Control-M**: endpoint de la Automation API, usuario/rol de servicio, ¿anotaciones habilitadas?, ¿qué `status` muestra un cíclico entre ciclos?
- [ ] **SNOW**: cuenta de integración (Table API), nombre exacto del grupo BCF (convención `fcg-…`), ¿se permite webhook saliente hacia OpenShift?
- [ ] **Teams**: bot o webhook de Workflows para cards con botones.
- [ ] **Hosting**: namespace en el cluster OpenShift de pruebas.
- [ ] **JobDoc**: ¿dónde vive y en qué formato? (necesario para `rerun_permitido`, `vacio_es_ok`, escalado).
- [ ] Ya existe un bot «Victor (automation)» que publica IR detectados en Teams: ¿se puede reutilizar su feed o hablar con sus dueños para no duplicar?
- [ ] «SAP jobs»: ¿SAP ERP o Service Access Points?
- [ ] Gestión de cambios: ¿una automatización que actúa en PRD necesita un TR / cambio estándar aprobado?

---

## 15. Referencias

**Internas (Amadeus)**
- Confluence *Batch Frontline Services* (FLS) y *TOF-PNS-BCF Global – Batch & Control-M Frontlines* (BCFGLB): ciclo de vida del IR, JobDocs, cobertura follow-the-sun.
- Confluence *FLS: Dashing to SNOW*: grupos funcionales `fcg-fls*`, Incident Tasks (PI).
- Página *[2026-06-24] Feedbacks* (BCFGLB): migración de automatización a ServiceNow, centralización de JobDocs.
- Propuesta de n8n self-hosted para Batch Frontline (chat del equipo, 22-dic-2026).
- Casos propios: agente de MUCCT4P (blast radius), WAIT HOST por secreto expirado, dependencia aguas arriba (PRMSRONWNA).

**Oficiales**
- Control-M Automation API — Run service: https://documents.bmc.com/supportu/controlm-saas/en-US/Documentation/API_Services_RunService.htm
- Control-M Automation API — Authentication service: https://documents.bmc.com/supportu/API/Monthly/en-US/Documentation/API_Services_AuthenticationService.htm
- Control-M Automation API — Guidelines (x-api-key, códigos HTTP): https://documents.bmc.com/supportu/controlm-saas/en-US/Documentation/Automation_API_Guidelines.htm
- Autorizaciones de la API (run/archive): https://documents.bmc.com/supportu/9.0.20/help/Main_help/en-US/94173.htm
- Stop Cyclic Run: https://documents.bmc.com/supportu/9.0.18/help/Main_help/fr-FR/1329.htm
- Maximum reruns: https://documents.bmc.com/supportu/9.0.22/help/Main_help/en-US/JefMaxRerun.htm
- BMC KA 000295961 (cíclico que falla N veces): https://bmcapps.my.site.com/casemgmt/sc_KnowledgeArticle?sfdcid=kA214000000d4RHCAY
- n8n — Error Trigger: https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-base.errortrigger
- n8n — Handle errors gracefully: https://docs.n8n.io/build/flow-logic/handle-errors-gracefully
- n8n — Execute Sub-workflow: https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-base.executeworkflow
- n8n — Execute Sub-workflow Trigger: https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-base.executeworkflowtrigger
- n8n — Wait: https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-base.wait
- n8n — ServiceNow node: https://docs.n8n.io/integrations/builtin/app-nodes/n8n-nodes-base.servicenow
- n8n — Microsoft Teams node: https://docs.n8n.io/integrations/builtin/app-nodes/n8n-nodes-base.microsoftteams

**Estándares de la industria**
- Google SRE book, cap. 7 «The Evolution of Automation at Google»: https://sre.google/sre-book/automation-at-google/
- Google SRE, Parte II (toil, automatización): https://sre.google/sre-book/part-II-principles/
- Meta — FBAR (auto-remediation): https://engineering.fb.com/2011/09/15/data-center-engineering/making-facebook-self-healing/ y https://atscaleconference.com/software-and-hardware-remediations-at-meta/
- Netflix — Winston (runbooks por eventos, sobre StackStorm): https://stackstorm.com/case-study-netflix/ y https://qconsf.com/sf2018/sf2016/system/files/presentation-slides/qconsf_2016_presentation.pdf
- LinkedIn — Nurse (auto-remediation): https://www.engineering.fyi/article/introducing-nurse-auto-remediation-at-linkedin
