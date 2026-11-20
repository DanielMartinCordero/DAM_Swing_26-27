# Memoria – Parte 1: Análisis de rendimiento deportivo (Java Swing + Apache POI)

## 1. Decisiones de diseño

El proyecto (Maven, Java 17, Apache POI 4.1.2) se organiza en paquetes con responsabilidades separadas:

| Paquete | Contenido |
|---|---|
| `modelo` | `Deportista`, `Entrenamiento`, `PruebaRendimiento`, `Club` (altas, modificaciones y bajas) y `Validador`. |
| `calculo` | `CalculadoraIndicadores` (todas las fórmulas), `Estadistica`, `AnalisisDeportista`, clases de resultados e `Interpretacion` (textos automáticos). |
| `excel` | `GeneradorExcel` (hojas, gráficos, fórmulas, formato condicional) y `EstilosExcel`. |
| `ui` | Ventana con pestañas: Deportistas, Entrenamientos, Pruebas, Análisis, Excel e Informe PDF. |
| `datos` | `RepositorioDatos` (`datos_club.dat`) y `DatosPrueba` (3 atletas, 10 semanas). |

- **Una sola fuente de cálculo.** Ninguna clase de interfaz o de Excel calcula indicadores: todas llaman a `CalculadoraIndicadores.analizar(...)`, que devuelve un `AnalisisDeportista`. Así la pantalla, el Excel y el PDF muestran los mismos resultados.
- **Validación centralizada.** Toda alta o modificación pasa por `Validador`, que acumula todos los errores y los muestra juntos: valores positivos, RPE 1–10, edad 10–99, marca entre 10:00 y 60:00, FC 40–220, fecha no futura, deportista existente e ID único. Para que **distancia y duración sean compatibles** se exige un ritmo entre 2,5 y 15 min/km; solo las sesiones de *Fuerza* admiten 0 km. Las fechas se leen en modo estricto (31/02 se rechaza).
- **Casos especiales controlados:** media 0 (CV no definido), desviación diaria 0 (monotonía no definida), menos de 2 tests (sin regresión), marcas iguales (R² no definido) y menos de 3 pares (sin Pearson). Se muestran como «datos insuficientes», «no definido» o «n.d.».
- **Semanas.** Se agrupan de lunes a domingo. Una semana es *completa* si sus 7 días están dentro del periodo. Las semanas sin sesiones cuentan con carga 0. Medias, estadística y monotonía usan solo semanas completas.
- **Desviación típica poblacional** (÷ n) en todo el proyecto.

## 2. Fórmulas implementadas (en Java)

- **Carga de sesión** = duración (min) × RPE (UA). Carga semanal = suma de las sesiones de la semana.
- **Media móvil** MM(t) = [C(t) + C(t−1) + C(t−2)] / 3, solo si las tres semanas son completas.
- **Monotonía** = media de las 7 cargas diarias / desviación típica diaria. **Tensión** = carga semanal × monotonía.
- **Estadística descriptiva** de cargas semanales y distancias por sesión: media, mediana, mínimo, máximo, desviación y CV = σ / media × 100.
- **Regresión** y = a + bx (x = semanas desde el primer test, y = segundos): b = [nΣxy − ΣxΣy] / [nΣx² − (Σx)²], a = ȳ − b·x̄, R² = 1 − SSres/SStot. Predicción para la semana siguiente al último test (extrapolación).
- **Pearson** entre la carga de la semana en la que se hizo cada test y la marca obtenida.
- **Comparativa:** se muestran por separado la mejor marca, la evolución respecto al primer test, los km semanales medios y la carga semanal media. La **puntuación compuesta** normaliza cada magnitud con min-max entre los deportistas (marca y evolución invertidas, porque menor es mejor; si todos son iguales vale 0,5) y aplica estos pesos: 50 % mejor marca, 30 % evolución, 10 % km y 10 % carga.

## 3. Libro Excel

Tiene las hojas **Resumen, Deportistas, Entrenamientos, Análisis y Rendimiento**, generadas a partir de los datos con `XSSFWorkbook`. Incluye estilos reutilizables (título, cabecera, bordes y formatos `0.00 "km"`, `#,##0 "UA"`, `0 "s"`, `0.0%` y fecha), cabecera inmovilizada, filtros y anchos ajustados.

- **Fórmulas:** totales de sesiones, km, minutos y carga en Resumen (`COUNT`/`SUM` sobre Entrenamientos) y la columna «Diferencia vs 1.er test» de Rendimiento (p. ej. `=D6-D5`).
- **Formato condicional:** RPE ≥ 8 en rojo, monotonía > 2 en naranja y evolución negativa (mejora) en verde o positiva en rojo.
- **Gráficos (XDDF):** km y carga semanal media por deportista (barras), carga semanal por deportista (líneas) y, para cada atleta, marcas reales frente a la recta ajustada (dispersión).
- El logotipo se inserta escalado con `picture.resize()`, así que no se deforma.

## 4. Interpretación de los resultados (datos de prueba, 07/09/2026–15/11/2026)

- **Lucía (A001):** su última marca es 35 s más rápida que el primer test (b = −4,22 s/semana, R² = 0,96). Su carga media fue de 1.470 UA y subió un 18,2 % entre la primera y la segunda mitad del periodo. La correlación carga–marca es fuerte y negativa (r = −0,86, 6 pares), pero con 6 puntos y sin control de otras variables **no puede afirmarse que la carga cause la mejora**.
- **Marcos (A002):** su marca se mantiene estable (b ≈ 0 s/semana, R² ≈ 0): la recta no explica las variaciones, que parecen ruido. La correlación es moderada (r = 0,42) con solo 5 pares.
- **Sara (A003):** solo tiene 2 tests, así que la tendencia (−2 s/semana) no es fiable y R² = 1 no es informativo. Su variabilidad de carga es alta (CV = 36,5 %) porque una semana no entrenó, y la monotonía de esa semana aparece como «no definida».
- **Ranking orientativo:** Lucía 83,9; Marcos 69,7; Sara 9,7.

## 5. Caso de prueba calculado a mano

`PruebaManual.java` compara cálculos hechos a mano con Java. Cargas diarias [300, 0, 315, 0, 120, 0, 0]: carga 735, media 105, σ = 134,40, monotonía 0,7812, tensión 574,2. Regresión con x = 0–3 e y = 1200, 1190, 1185, 1170: b = −9,5, a = 1200,5, R² = 0,9627, predicción 1162,5 s. Las 19 comprobaciones dan **OK**.
