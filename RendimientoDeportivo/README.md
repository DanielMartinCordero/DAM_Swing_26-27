# Centro de Rendimiento Deportivo (2.º DAM)

Aplicación Java Swing con dos partes:
- **Parte 1:** gestión de deportistas, sesiones y tests, indicadores y libro Excel (Apache POI 4.1.2).
- **Parte 2:** informe individual en PDF (Apache PDFBox 3.0.1, con gráficos de JFreeChart 1.5.3).

## Cómo ejecutarlo
1. Abre la carpeta en NetBeans (File > Open Project). Es un proyecto Maven y se necesita **JDK 17 o superior**.
2. Clean and Build: Maven descarga las dependencias del `pom.xml`.
3. Run: la clase principal es `com.club.rendimiento.App`. El directorio de trabajo debe ser la raíz del proyecto (NetBeans lo hace por defecto), porque se usan las carpetas `fuentes/` e `imagenes/`.
4. La primera vez se cargan los **datos de prueba** (3 atletas y 10 semanas). Los cambios se guardan en `datos_club.dat`. Para volver a los datos de prueba: menú *Archivo > Cargar datos de prueba*.

## Entregables
- **Excel:** pestaña *Exportar Excel* > «Todo el registro» > *Exportar Excel...*
- **PDF de dos deportistas:** pestaña *Informe PDF*. Elige Lucía (A001), pulsa *Generar PDF...* y repite con Sara (A003), que no tiene foto, para ver la imagen genérica y el caso de solo 2 tests.
- **Caso de prueba manual:** ejecuta `com.club.rendimiento.prueba.PruebaManual` (clic derecho > Run File).
- **Memoria y explicación:** carpeta `docs/`.

## Recursos
- `fuentes/`: Liberation Sans (licencia SIL OFL, libre).
- `imagenes/`: logotipo del club ficticio, imagen genérica y dos fotos de ejemplo. Para usar fotos reales basta con sustituir `imagenes/fotos/A001.png` o elegir otra imagen en la ficha del deportista.
