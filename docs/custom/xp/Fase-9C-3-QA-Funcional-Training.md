# RuneScape Custom — Fase 9C-3

## Documentación final del QA manual de TRAINING

Fecha de documentación: 2026-12-02.

## 1. Objetivo, alcance y procedencia

Registrar los resultados reales de QA manual comunicados por el propietario después de completar la Fase 9B-3C en Void Custom 2.12.0 y preparar la rama para revisión mediante Pull Request.

**El propietario realizó estas pruebas y reportó los resultados a Codex. Codex no ejecutó ni observó directamente las sesiones de juego.** La fecha exacta de ejecución manual no fue suministrada; la fecha anterior corresponde a este registro documental.

El alcance manual comprende arranque e inicio de sesión, Cooking con Shark, Crafting mediante corte de Uncut sapphire con Chisel, Firemaking con Logs normales y persistencia de XP de Firemaking tras cerrar sesión y reiniciar el servidor.

Este documento no modifica la implementación, las recetas, la configuración ni los datos de personajes.

## 2. Rama y baseline

|             Referencia              |            Valor verificado al comenzar esta documentación             |
|-------------------------------------|------------------------------------------------------------------------|
| Rama de trabajo                     | `feature/xp-origin-training-complete`                                  |
| HEAD inicial                        | `a69f8d4560e918c3d350d7d57a56fd182e06d695`                             |
| Commit de implementación conservado | `a69f8d456` — `feat(game): complete training XP origin classification` |
| Commit de formato conservado        | `95fb2eff1` — `style(docs): normalize Markdown for Spotless`           |
| Baseline estable                    | `stable/2.12.0`                                                        |
| Commit del baseline local           | `21ec9c3a8a0baa0ac32705c3c12c6c3ec4e70909`                             |
| Estado inicial de Git               | Limpio                                                                 |

El baseline estable es antecesor del HEAD inicial. Se conservan los commits existentes de implementación y formato; esta fase añade únicamente documentación y no modifica la rama estable.

## 3. Configuración empleada según el propietario

|         Escenario          | Custom XP | Factor TRAINING |         Factor de habilidad | Factor custom efectivo |
|----------------------------|-----------|----------------:|----------------------------:|-----------------------:|
| Cooking — Shark, control   | OFF       |     No aplicado |                 No aplicado |                     1× |
| Cooking — Shark            | ON        |              2× |                  Cooking 3× |                     6× |
| Crafting — Sapphire        | ON        |              2× | Crafting 1×, predeterminado |                     2× |
| Firemaking — Logs normales | ON        |              2× |               Firemaking 1× |                     2× |

Para los escenarios ON reportados, el cálculo esperado es:

```text
XP esperada = XP base de la acción × factor TRAINING × factor de habilidad
```

Los factores se registran tal como fueron comunicados. No se inspeccionó ni modificó `game.properties`, no se adjunta una copia de la configuración operativa y no se atribuyen valores a otros ajustes o bonificaciones no especificados en este reporte. Las mediciones son coherentes con los factores de la tabla.

## 4. Arranque e inicio de sesión

El propietario confirmó que:

- Void Custom inició correctamente desde `:game:run`.
- Pudo iniciar sesión con el personaje de pruebas.
- No reportó errores de arranque.

**Resultado: PASS según el reporte del propietario.** La referencia a `:game:run` describe su ejecución previa; Codex no inició el servidor durante esta fase documental. No se realizó una revisión independiente de logs de esa sesión.

## 5. XP esperada frente a obtenida

Los separadores de miles en las cifras siguientes son comas, siguiendo las mediciones proporcionadas.

|    Prueba     |                 Acción                  | XP base | Cálculo esperado | XP esperada | XP observada por el propietario | Resultado |
|---------------|-----------------------------------------|--------:|------------------|------------:|--------------------------------:|-----------|
| Cooking OFF   | Cocinar un Shark correctamente          |     210 | `210 × 1`        |         210 |                             210 | PASS      |
| Cooking ON    | Cocinar un Shark correctamente          |     210 | `210 × 2 × 3`    |       1,260 |                           1,260 | PASS      |
| Crafting ON   | Cortar Uncut sapphire utilizando Chisel |      50 | `50 × 2 × 1`     |         100 |                             100 | PASS      |
| Firemaking ON | Encender Logs normales                  |      40 | `40 × 2 × 1`     |          80 |                              80 | PASS      |

### Cooking — Shark

El control con Custom XP OFF concedió 210 XP. Con Custom XP ON, TRAINING 2× y Cooking 3×, la concesión observada fue 1,260 XP por Shark. La comparación coincide con un factor custom efectivo 6× en esta acción.

### Crafting — Sapphire

El corte de Uncut sapphire con Chisel concedió 100 XP frente a una base de receta de 50 XP. Coincide con TRAINING 2× y el factor predeterminado de Crafting 1×.

**Esta prueba valida una ruta representativa del helper `ItemOnItems`; no valida manualmente todas las recetas que lo utilizan.**

### Firemaking — Logs normales

Encender Logs normales concedió 80 XP frente a una base de 40 XP. Coincide con TRAINING 2× y Firemaking 1×. El propietario repitió esta acción después del reinicio con el mismo incremento observado.

## 6. Validación de persistencia

Secuencia comunicada por el propietario:

1. Registró un total de Firemaking de **618,417 XP** antes del reinicio.
2. Cerró sesión, detuvo Void Custom y volvió a iniciarlo.
3. Confirmó que la XP de Firemaking persistió correctamente.
4. Encendió otro Logs normal y observó nuevamente **80 XP** por la acción.
5. Confirmó que la experiencia siguió acumulándose normalmente.

**Resultado: PASS según observación del propietario.**

El total matemático esperado tras la nueva acción es `618,417 + 80 = 618,497 XP`. **618,497 XP es un cálculo derivado, no una lectura final observada explícitamente ni reportada como tal.** No se dispone de otra cifra explícita del contador final.

Codex no accedió a archivos de personajes, inventarios, persistencia o respaldos para elaborar este registro. Esta evidencia corresponde al cierre de sesión y reinicio ordenados descritos; no acredita recuperación tras un cierre abrupto ni persistencia manual de todas las habilidades.

## 7. Relación con las pruebas automatizadas de 9B-3C

El [informe de la Fase 9B-3C](Fase-9B-3C-Training-Completo.md), sección 10, registra el siguiente resultado de las suites completas:

| Módulo | Casos reportados | Aprobados | Fallos | Errores | Omitidos |
|--------|-----------------:|----------:|-------:|--------:|---------:|
| Engine |            1,448 |     1,445 |      0 |       0 |        3 |
| Game   |            4,801 |     4,800 |      0 |       0 |        1 |
| Total  |            6,249 |     6,245 |      0 |       0 |        4 |

Por tanto, **6,249 es el total reportado, no el número de casos aprobados**: 6,245 aprobaron y cuatro quedaron omitidos. El informe previo identifica las omisiones y registra el comando `:engine:test :game:test spotlessCheck`, finalizado correctamente tras las correcciones de aquella fase.

9B-3C documenta 59 casos añadidos: 55 funcionales, tres de recetas/caché y uno de persistencia. Esta fase conserva esa evidencia histórica; no volvió a ejecutar las suites ni volvió a contar los resultados XML.

Las pruebas automatizadas y el QA manual son evidencias complementarias. Las primeras respaldan las rutas y regresiones incluidas en sus casos; las sesiones del propietario aportan observaciones reales de arranque, cliente, acciones representativas y persistencia tras reinicio. Ninguna de estas evidencias debe presentarse como cobertura funcional exhaustiva.

## 8. Limitaciones del QA manual

- No se declara validación manual completa de las 19 habilidades con rutas TRAINING documentadas en 9B-3C.
- No se declara validación manual de las 270 definiciones de recetas clasificadas en esa fase.
- Sapphire representa una ruta de `ItemOnItems`, no todas sus recetas, variantes, requisitos, lotes o fallos.
- El control OFF reportado en esta sesión corresponde a Cooking. No se inventan controles OFF adicionales para Crafting o Firemaking.
- La persistencia manual reportada corresponde a Firemaking, al personaje de pruebas y a un reinicio ordenado. No acredita todos los personajes, habilidades o escenarios de fallo.
- No se aportaron contadores completos antes/después de cada acción, una lectura explícita del total final de Firemaking, capturas, logs o una matriz exhaustiva de configuración.
- No se evaluaron manualmente en este reporte las rutas híbridas o UNKNOWN pendientes descritas en 9B-3C ni otras categorías de origen.
- Codex documenta los resultados proporcionados y verifica su coherencia aritmética; no los presenta como pruebas manuales propias.

Los registros anteriores de QA del piloto TRAINING y de Combat/Slayer permanecen separados en [Fase 9C-1](Fase-9C-1-QA-Funcional-Training.md) y [Fase 9C-2](Fase-9C-2-QA-Funcional-Combat-Slayer.md).

## 9. Dictamen y cierre de alcance

**GO para revisión mediante Pull Request.** Los resultados manuales reportados coinciden con la XP esperada en Cooking, Crafting y Firemaking; el propietario confirmó arranque, inicio de sesión, persistencia de Firemaking y acumulación posterior al reinicio. Esta evidencia complementa las suites automatizadas registradas en 9B-3C dentro de las limitaciones anteriores.

El dictamen habilita la revisión de la rama; no equivale a aprobación de merge, despliegue ni validación manual exhaustiva de TRAINING.

El alcance de 9C-3 queda limitado a este documento, su comprobación de formato y un commit local descriptivo. No incluye cambios funcionales, cambios de configuración, arranque del servidor, modificaciones de personajes o respaldos, cambios de tags, push, creación de PR ni inicio de otra fase.
