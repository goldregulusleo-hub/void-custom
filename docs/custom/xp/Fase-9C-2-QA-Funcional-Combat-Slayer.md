# Fase 9C-2 — QA funcional de Combat y Slayer

Fecha de registro: 2026-11-30. Evidencia comunicada por el propietario durante la Fase 9B-3C; estas sesiones manuales no fueron ejecutadas ni observadas directamente por Codex. Las pruebas automatizadas de Codex se registran por separado en `Fase-9B-3C-Training-Completo.md`.

## Combat OFF

Hill Giant, estilo Accurate:

|  Habilidad   |     Antes |   Después | Incremento observado |
|--------------|----------:|----------:|---------------------:|
| Attack       | 3,979,334 | 3,979,474 |               140 XP |
| Constitution | 7,864,078 | 7,864,124 |                46 XP |

## Combat ON

Configuración reportada: COMBAT 2×, Attack 1.5× (factor efectivo 3×) y Constitution 1× (factor efectivo 2×).

|  Habilidad   |     Antes |   Después | Incremento observado |
|--------------|----------:|----------:|---------------------:|
| Attack       | 3,979,474 | 3,979,894 |               420 XP |
| Constitution | 7,864,124 | 7,864,217 |                93 XP |

Los contadores enteros visibles de Constitution requieren considerar las décimas internas y su acumulación; los datos comunicados se conservan tal como fueron reportados.

## Slayer

NPC: Kalphite Worker.

- Medición controlada OFF: 40 XP.
- COMBAT 2× y Slayer 3×: 240 XP, factor efectivo 6×.
- TRAINING OFF no interfirió con COMBAT.
- El contador de tarea disminuyó exactamente una unidad por muerte con Custom XP ON y OFF.
- Existió una medición inicial aislada de +80 XP. Su causa no quedó determinada; se conserva como observación pendiente, sin atribuirla a un defecto ni presentarla como explicación confirmada.

## Alcance de la evidencia

Estos resultados documentan la observación manual del propietario. No sustituyen las pruebas automatizadas de regresión ni acreditan por sí mismos todas las variantes de combate, familiares, persistencia o configuración. No se incluyen datos privados del personaje, archivos de guardado ni cambios de configuración externa.
