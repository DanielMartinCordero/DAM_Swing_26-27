package com.club.rendimiento.excel;

import com.club.rendimiento.util.Rutas;
import com.club.rendimiento.calculo.AnalisisDeportista;
import com.club.rendimiento.calculo.CalculadoraIndicadores;
import com.club.rendimiento.calculo.ComparativaDeportista;
import com.club.rendimiento.calculo.ResultadoRegresion;
import com.club.rendimiento.calculo.ResumenEstadistico;
import com.club.rendimiento.calculo.SemanaEntrenamiento;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Entrenamiento;
import com.club.rendimiento.modelo.PruebaRendimiento;
import com.club.rendimiento.util.Formato;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.ComparisonOperator;
import org.apache.poi.ss.usermodel.ConditionalFormattingRule;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.PatternFormatting;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.SheetConditionalFormatting;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xddf.usermodel.PresetColor;
import org.apache.poi.xddf.usermodel.XDDFColor;
import org.apache.poi.xddf.usermodel.XDDFLineProperties;
import org.apache.poi.xddf.usermodel.XDDFNoFillProperties;
import org.apache.poi.xddf.usermodel.XDDFShapeProperties;
import org.apache.poi.xddf.usermodel.XDDFSolidFillProperties;
import org.apache.poi.xddf.usermodel.chart.AxisCrossBetween;
import org.apache.poi.xddf.usermodel.chart.AxisCrosses;
import org.apache.poi.xddf.usermodel.chart.AxisPosition;
import org.apache.poi.xddf.usermodel.chart.BarDirection;
import org.apache.poi.xddf.usermodel.chart.ChartTypes;
import org.apache.poi.xddf.usermodel.chart.LegendPosition;
import org.apache.poi.xddf.usermodel.chart.MarkerStyle;
import org.apache.poi.xddf.usermodel.chart.XDDFBarChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFCategoryAxis;
import org.apache.poi.xddf.usermodel.chart.XDDFChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFChartLegend;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSourcesFactory;
import org.apache.poi.xddf.usermodel.chart.XDDFNumericalDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFScatterChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFValueAxis;
import org.apache.poi.xssf.usermodel.XSSFChart;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Genera el libro Excel del club con Apache POI 4.1.2.
 * Todos los indicadores vienen ya calculados de CalculadoraIndicadores; aquí solo se presentan.
 */
public class GeneradorExcel {

    private static final int FILA_CABECERA = 3;   // fila 4 de Excel

    private final Club club;
    private final LocalDate desde;
    private final LocalDate hasta;
    private final String rutaLogo;

    private XSSFWorkbook libro;
    private EstilosExcel est;
    private List<AnalisisDeportista> analisis;

    public GeneradorExcel(Club club, LocalDate desde, LocalDate hasta, String rutaLogo) {
        this.club = club;
        this.desde = desde;
        this.hasta = hasta;
        this.rutaLogo = rutaLogo;
    }

    public static boolean verificarArchivoExistente(String nombreArchivo) {
        return new File(nombreArchivo).exists();
    }

    public void generar(File destino) throws IOException {
        File carpeta = destino.getAbsoluteFile().getParentFile();
        if (carpeta == null || !carpeta.isDirectory()) {
            throw new IOException("La carpeta de destino no existe: " + carpeta);
        }
        if (!carpeta.canWrite()) {
            throw new IOException("No hay permiso de escritura en la carpeta " + carpeta);
        }
        analisis = club.getDeportistas().stream()
                .map(d -> CalculadoraIndicadores.analizar(club, d, desde, hasta))
                .collect(Collectors.toList());

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            libro = wb;
            est = new EstilosExcel(wb);
            XSSFSheet hResumen = wb.createSheet("Resumen");
            XSSFSheet hDeportistas = wb.createSheet("Deportistas");
            XSSFSheet hEntrenamientos = wb.createSheet("Entrenamientos");
            XSSFSheet hAnalisis = wb.createSheet("Análisis");
            XSSFSheet hRendimiento = wb.createSheet("Rendimiento");

            hojaDeportistas(hDeportistas);
            int filasEntrenamientos = hojaEntrenamientos(hEntrenamientos);
            hojaAnalisis(hAnalisis);
            hojaRendimiento(hRendimiento);
            hojaResumen(hResumen, filasEntrenamientos);

            wb.setForceFormulaRecalculation(true);
            try (FileOutputStream archivo = new FileOutputStream(destino)) {
                wb.write(archivo);
            }
        }
    }

    // ================================================================== Hoja Resumen

    private void hojaResumen(XSSFSheet h, int numSesiones) throws IOException {
        boolean hayLogo = rutaLogo != null && Rutas.archivo(rutaLogo).isFile();
        int colTexto = hayLogo ? 2 : 0;
        celdaCombinada(h, 0, colTexto, colTexto + 6, club.getNombre(), est.titulo);
        h.getRow(0).setHeightInPoints(30);
        celdaCombinada(h, 1, colTexto, colTexto + 6, "Resumen del club · periodo "
                + Formato.fecha(desde) + " - " + Formato.fecha(hasta), est.subtitulo);
        celdaCombinada(h, 2, colTexto, colTexto + 6, "Generado el " + Formato.fecha(LocalDate.now()), est.subtitulo);

        int f = 5;
        celdaCombinada(h, f++, 0, 7, "Indicadores generales", est.seccion);
        // Fórmulas de Excel sobre la hoja Entrenamientos (datos desde la fila 5)
        String fin = String.valueOf(FILA_CABECERA + 1 + numSesiones);
        String ini = String.valueOf(FILA_CABECERA + 2);
        f = indicador(h, f, "Número de deportistas", club.getDeportistas().size(), est.entero);
        f = indicadorFormula(h, f, "Sesiones registradas (todo el registro)",
                numSesiones == 0 ? null : "COUNT(Entrenamientos!A" + ini + ":A" + fin + ")", est.entero);
        f = indicadorFormula(h, f, "Kilómetros totales (todo el registro)",
                numSesiones == 0 ? null : "SUM(Entrenamientos!G" + ini + ":G" + fin + ")", est.km);
        f = indicadorFormula(h, f, "Tiempo total entrenado, min (todo el registro)",
                numSesiones == 0 ? null : "SUM(Entrenamientos!F" + ini + ":F" + fin + ")", est.entero);
        f = indicadorFormula(h, f, "Carga total (todo el registro)",
                numSesiones == 0 ? null : "SUM(Entrenamientos!J" + ini + ":J" + fin + ")", est.ua);
        f = indicador(h, f, "Sesiones en el periodo", analisis.stream().mapToInt(AnalisisDeportista::getNumSesiones).sum(), est.entero);
        f = indicador(h, f, "Kilómetros en el periodo", analisis.stream().mapToDouble(AnalisisDeportista::getKmTotales).sum(), est.km);
        f = indicador(h, f, "Carga en el periodo", analisis.stream().mapToDouble(AnalisisDeportista::getCargaTotal).sum(), est.ua);

        f += 1;
        celdaCombinada(h, f++, 0, 7, "Comparativa de deportistas (periodo)", est.seccion);
        cabecera(h, f++, "Posición", "Deportista", "Mejor marca (s)", "Mejor marca", "Evolución vs 1.er test",
                "Km semanales medios", "Carga semanal media", "Puntuación (0-100)");
        int primera = f;
        int pos = 1;
        for (ComparativaDeportista c : CalculadoraIndicadores.comparar(club, desde, hasta)) {
            Row r = fila(h, f++);
            celda(r, 0, pos++, est.entero);
            celda(r, 1, c.deportista().getNombre(), est.texto);
            celda(r, 2, c.mejorMarca(), est.segundos);
            celda(r, 3, c.mejorMarca() == null ? "-" : Formato.marca(c.mejorMarca()), est.textoCentrado);
            celda(r, 4, c.evolucionSeg(), est.segundos);
            celda(r, 5, c.kmSemanalesMedios(), est.km);
            celda(r, 6, c.cargaSemanalMedia(), est.ua);
            celda(r, 7, c.puntuacion(), est.decimal2);
        }
        int ultima = f - 1;
        colorearSigno(h, new CellRangeAddress(primera, ultima, 4, 4));
        celdaCombinada(h, f++, 0, 7, "Puntuación orientativa: cada magnitud se normaliza con min-max entre deportistas "
                + "(marca y evolución invertidas, menor es mejor). Pesos: 50 % mejor marca, 30 % evolución, "
                + "10 % km y 10 % carga. Si falta alguna magnitud no se calcula.", est.nota);
        ajustarColumnas(h, 8);
        h.setColumnWidth(1, 26 * 256);

        if (ultima >= primera) {
            CellRangeAddress nombres = new CellRangeAddress(primera, ultima, 1, 1);
            graficoCategorias(h, "Km semanales medios por deportista", "Deportista", "km / semana",
                    nombres, List.of("Km semanales medios"), List.of(new CellRangeAddress(primera, ultima, 5, 5)),
                    0, f + 1, 4, f + 18, false);
            graficoCategorias(h, "Carga semanal media por deportista", "Deportista", "UA / semana",
                    nombres, List.of("Carga semanal media"), List.of(new CellRangeAddress(primera, ultima, 6, 6)),
                    4, f + 1, 9, f + 18, false);
        }
        // El logo se inserta al final, con los anchos de columna ya definitivos, para que no se deforme
        if (hayLogo) insertarLogo(h);
    }

    private int indicador(XSSFSheet h, int f, String nombre, double valor, CellStyle estilo) {
        Row r = fila(h, f);
        celda(r, 0, nombre, est.etiqueta);
        celdaCombinadaVacia(h, f, 0, 1);
        celda(r, 2, valor, estilo);
        return f + 1;
    }

    private int indicadorFormula(XSSFSheet h, int f, String nombre, String formula, CellStyle estilo) {
        Row r = fila(h, f);
        celda(r, 0, nombre, est.etiqueta);
        celdaCombinadaVacia(h, f, 0, 1);
        Cell c = r.createCell(2);
        if (formula == null) c.setCellValue(0); else c.setCellFormula(formula);
        c.setCellStyle(estilo);
        return f + 1;
    }

    /**
     * Inserta el logotipo con 70 px de alto y el ancho que corresponde a su proporción original.
     * Se calcula el tamaño a mano (en EMU) porque picture.resize() de POI 4.1.2 lo deforma en esta hoja.
     */
    private boolean insertarLogo(XSSFSheet h) {
        byte[] bytes;
        BufferedImage imagen;
        try (InputStream inputStream = new FileInputStream(Rutas.archivo(rutaLogo))) {
            bytes = IOUtils.toByteArray(inputStream);
            imagen = ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (IOException e) {
            return false;   // sin logo no se bloquea la generación
        }
        if (imagen == null) return false;
        int alto = 70;
        int ancho = Math.round(alto * (float) imagen.getWidth() / imagen.getHeight());
        int pictureIdx = libro.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
        XSSFDrawing drawing = h.createDrawingPatriarch();
        ClientAnchor anchor = libro.getCreationHelper().createClientAnchor();
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        // Fila 1 mide 30 pt (40 px) y las filas 2-3, 20 px: el logo ocupa desde A1 hasta 'alto' px más abajo
        anchor.setCol1(0);
        anchor.setRow1(0);
        anchor.setCol2(0);
        anchor.setDx2(ancho * Units.EMU_PER_PIXEL);
        int restante = alto - 40;
        int fila = 1;
        while (restante > 20) {
            restante -= 20;
            fila++;
        }
        anchor.setRow2(fila);
        anchor.setDy2(restante * Units.EMU_PER_PIXEL);
        drawing.createPicture(anchor, pictureIdx);
        return true;
    }

    // ================================================================== Hoja Deportistas

    private void hojaDeportistas(XSSFSheet h) {
        titulo(h, "Fichas de deportistas", club.getDeportistas().size() + " deportistas registrados", 8);
        cabecera(h, FILA_CABECERA, "ID", "Nombre", "Edad", "Categoría", "Objetivo de competición",
                "Marca inicial 5 km (s)", "Marca inicial", "Fotografía");
        int f = FILA_CABECERA + 1;
        for (Deportista d : club.getDeportistas()) {
            Row r = fila(h, f++);
            celda(r, 0, d.getId(), est.textoCentrado);
            celda(r, 1, d.getNombre(), est.texto);
            celda(r, 2, d.getEdad(), est.entero);
            celda(r, 3, d.getCategoria(), est.texto);
            celda(r, 4, d.getObjetivo(), est.texto);
            celda(r, 5, d.getMarcaInicial5k(), est.segundos);
            celda(r, 6, Formato.marca(d.getMarcaInicial5k()), est.textoCentrado);
            celda(r, 7, d.getRutaFoto() == null ? "Sin fotografía" : d.getRutaFoto(), est.texto);
        }
        cerrarTabla(h, f - 1, 8);
    }

    // ================================================================== Hoja Entrenamientos

    /** Devuelve el número de sesiones escritas (para las fórmulas del Resumen). */
    private int hojaEntrenamientos(XSSFSheet h) {
        List<Entrenamiento> sesiones = club.getEntrenamientos();
        titulo(h, "Registro de entrenamientos", "Registro completo · carga = duración × RPE (UA)", 11);
        cabecera(h, FILA_CABECERA, "ID", "Fecha", "ID deportista", "Deportista", "Tipo", "Duración (min)",
                "Distancia", "FC media (ppm)", "RPE", "Carga", "Ritmo (min/km)");
        int f = FILA_CABECERA + 1;
        for (Entrenamiento e : sesiones) {
            Row r = fila(h, f++);
            celda(r, 0, e.getId(), est.entero);
            celda(r, 1, e.getFecha(), est.fecha);
            celda(r, 2, e.getIdDeportista(), est.textoCentrado);
            celda(r, 3, club.buscarDeportista(e.getIdDeportista()).map(Deportista::getNombre).orElse("?"), est.texto);
            celda(r, 4, e.getTipo(), est.texto);
            celda(r, 5, e.getDuracionMin(), est.entero);
            celda(r, 6, e.getDistanciaKm(), est.km);
            celda(r, 7, e.getFcMedia(), est.entero);
            celda(r, 8, e.getRpe(), est.entero);
            celda(r, 9, e.getCarga(), est.ua);
            if (e.getRitmo() == null) celda(r, 10, "-", est.textoCentrado);
            else celda(r, 10, e.getRitmo(), est.decimal2);
        }
        cerrarTabla(h, f - 1, 11);
        if (!sesiones.isEmpty()) {
            // Formato condicional: sesiones muy intensas (RPE >= 8) en rojo claro
            SheetConditionalFormatting scf = h.getSheetConditionalFormatting();
            ConditionalFormattingRule regla = scf.createConditionalFormattingRule(ComparisonOperator.GE, "8");
            PatternFormatting relleno = regla.createPatternFormatting();
            relleno.setFillBackgroundColor(IndexedColors.ROSE.getIndex());
            relleno.setFillPattern(PatternFormatting.SOLID_FOREGROUND);
            scf.addConditionalFormatting(new CellRangeAddress[]{
                    new CellRangeAddress(FILA_CABECERA + 1, f - 1, 8, 8)}, regla);
        }
        return sesiones.size();
    }

    // ================================================================== Hoja Análisis

    private void hojaAnalisis(XSSFSheet h) {
        titulo(h, "Análisis de carga semanal", "Periodo " + Formato.fecha(desde) + " - " + Formato.fecha(hasta)
                + " · semanas de lunes a domingo", 10);

        // --- A. Tabla semanal (con filtro)
        cabecera(h, FILA_CABECERA, "Deportista", "Semana (lunes)", "Semana completa", "Sesiones", "Km",
                "Minutos", "Carga", "Media móvil 3 sem.", "Monotonía", "Tensión");
        int f = FILA_CABECERA + 1;
        for (AnalisisDeportista a : analisis) {
            for (SemanaEntrenamiento s : a.getSemanas()) {
                Row r = fila(h, f++);
                celda(r, 0, a.getDeportista().getNombre(), est.texto);
                celda(r, 1, s.getLunes(), est.fecha);
                celda(r, 2, s.isCompleta() ? "Sí" : "No", est.textoCentrado);
                celda(r, 3, s.getSesiones(), est.entero);
                celda(r, 4, s.getKm(), est.km);
                celda(r, 5, s.getMinutos(), est.entero);
                celda(r, 6, s.getCarga(), est.ua);
                if (s.getMediaMovil() == null) celda(r, 7, "datos insuficientes", est.textoCentrado);
                else celda(r, 7, s.getMediaMovil(), est.ua);
                if (!s.isCompleta()) {
                    celda(r, 8, "semana incompleta", est.textoCentrado);
                    celda(r, 9, "-", est.textoCentrado);
                } else if (s.getMonotonia() == null) {
                    celda(r, 8, "no definida (σ = 0)", est.textoCentrado);
                    celda(r, 9, "-", est.textoCentrado);
                } else {
                    celda(r, 8, s.getMonotonia(), est.decimal2);
                    celda(r, 9, s.getTension(), est.ua);
                }
            }
        }
        int finA = f - 1;
        cerrarTabla(h, finA, 10);
        if (finA > FILA_CABECERA) {
            SheetConditionalFormatting scf = h.getSheetConditionalFormatting();
            ConditionalFormattingRule regla = scf.createConditionalFormattingRule(ComparisonOperator.GT, "2");
            PatternFormatting relleno = regla.createPatternFormatting();
            relleno.setFillBackgroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
            relleno.setFillPattern(PatternFormatting.SOLID_FOREGROUND);
            scf.addConditionalFormatting(new CellRangeAddress[]{
                    new CellRangeAddress(FILA_CABECERA + 1, finA, 8, 8)}, regla);
        }

        // --- B. Carga semanal por deportista (tabla pivotada + gráfico)
        f += 2;
        celdaCombinada(h, f++, 0, 9, "Carga semanal por deportista (UA)", est.seccion);
        int inicioB = f;
        String[] cab = new String[analisis.size() + 1];
        cab[0] = "Semana";
        for (int i = 0; i < analisis.size(); i++) cab[i + 1] = analisis.get(i).getDeportista().getNombre();
        cabecera(h, f++, cab);
        int primeraB = f;
        int numSemanas = analisis.isEmpty() ? 0 : analisis.get(0).getSemanas().size();
        for (int w = 0; w < numSemanas; w++) {
            Row r = fila(h, f++);
            SemanaEntrenamiento s0 = analisis.get(0).getSemanas().get(w);
            celda(r, 0, s0.getEtiqueta() + (s0.isCompleta() ? "" : "*"), est.textoCentrado);
            for (int i = 0; i < analisis.size(); i++) {
                celda(r, i + 1, analisis.get(i).getSemanas().get(w).getCarga(), est.ua);
            }
        }
        int ultimaB = f - 1;
        celdaCombinada(h, f++, 0, 9, "* semana incompleta (no entra en medias móviles ni en la estadística)", est.nota);
        if (numSemanas > 0 && !analisis.isEmpty()) {
            List<String> nombres = new ArrayList<>();
            List<CellRangeAddress> rangos = new ArrayList<>();
            for (int i = 0; i < analisis.size(); i++) {
                nombres.add(analisis.get(i).getDeportista().getNombre());
                rangos.add(new CellRangeAddress(primeraB, ultimaB, i + 1, i + 1));
            }
            int col = analisis.size() + 2;
            graficoCategorias(h, "Carga semanal por deportista", "Semana (lunes)", "Carga (UA)",
                    new CellRangeAddress(primeraB, ultimaB, 0, 0), nombres, rangos,
                    col, inicioB, col + 9, inicioB + 20, true);
        }
        f = Math.max(f, inicioB + 22);

        // --- C. Estadística descriptiva
        celdaCombinada(h, f++, 0, 9, "Estadística descriptiva (semanas completas / sesiones con distancia)", est.seccion);
        cabecera(h, f++, "Deportista", "Serie", "n", "Media", "Mediana", "Mínimo", "Máximo", "Desv. típica", "CV");
        for (AnalisisDeportista a : analisis) {
            f = filaEstadistica(h, f, a.getDeportista().getNombre(), "Carga semanal (UA)", a.getEstCargaSemanal(), est.ua);
            f = filaEstadistica(h, f, a.getDeportista().getNombre(), "Distancia por sesión (km)", a.getEstDistanciaSesion(), est.km);
        }
        celdaCombinada(h, f++, 0, 9, "Desviación típica poblacional (÷ n). CV = desviación / media × 100; "
                + "no definido si la media es 0.", est.nota);

        // --- D. Regresión y correlación
        f += 1;
        celdaCombinada(h, f++, 0, 9, "Regresión de la marca (y = a + b·x) y correlación carga-marca", est.seccion);
        cabecera(h, f++, "Deportista", "Nº tests", "a (s)", "b (s/semana)", "R²", "Tendencia",
                "Predicción próx. semana", "r de Pearson", "Pares", "Fuerza");
        for (AnalisisDeportista a : analisis) {
            Row r = fila(h, f++);
            celda(r, 0, a.getDeportista().getNombre(), est.texto);
            celda(r, 1, a.getPruebas().size(), est.entero);
            ResultadoRegresion rg = a.getRegresion();
            if (rg == null) {
                for (int c = 2; c <= 6; c++) celda(r, c, c == 5 ? "datos insuficientes" : "-", est.textoCentrado);
            } else {
                celda(r, 2, rg.a(), est.decimal2);
                celda(r, 3, rg.b(), est.decimal2);
                if (rg.r2() == null) celda(r, 4, "no definido", est.textoCentrado);
                else celda(r, 4, rg.r2(), est.decimal2);
                celda(r, 5, rg.tendencia() + (rg.esPocoFiable() ? " (2 tests)" : ""), est.textoCentrado);
                celda(r, 6, Formato.marca(rg.prediccion()), est.textoCentrado);
            }
            Double pr = a.getCorrelacion().r();
            if (pr == null) celda(r, 7, "no calculable", est.textoCentrado);
            else celda(r, 7, pr, est.decimal2);
            celda(r, 8, a.getCorrelacion().n(), est.entero);
            celda(r, 9, a.getCorrelacion().fuerza(), est.textoCentrado);
        }
        celdaCombinada(h, f, 0, 9, "x = semanas desde el primer test; y = marca en segundos. La predicción es una "
                + "extrapolación, no una garantía. Correlación no implica causalidad.", est.nota);

        ajustarColumnas(h, Math.max(10, analisis.size() + 1));
        h.createFreezePane(0, FILA_CABECERA + 1);
    }

    private int filaEstadistica(XSSFSheet h, int f, String nombre, String serie, ResumenEstadistico e, CellStyle formato) {
        Row r = fila(h, f);
        celda(r, 0, nombre, est.texto);
        celda(r, 1, serie, est.texto);
        if (e == null) {
            celda(r, 2, 0, est.entero);
            for (int c = 3; c <= 8; c++) celda(r, c, "sin datos", est.textoCentrado);
        } else {
            celda(r, 2, e.n(), est.entero);
            celda(r, 3, e.media(), formato);
            celda(r, 4, e.mediana(), formato);
            celda(r, 5, e.minimo(), formato);
            celda(r, 6, e.maximo(), formato);
            celda(r, 7, e.desviacion(), formato);
            if (e.cv() == null) celda(r, 8, "no definido", est.textoCentrado);
            else celda(r, 8, e.cv() / 100.0, est.porcentaje);
        }
        return f + 1;
    }

    // ================================================================== Hoja Rendimiento

    private void hojaRendimiento(XSSFSheet h) {
        titulo(h, "Rendimiento en 5 km", "Histórico de tests del periodo y recta de regresión", 7);
        cabecera(h, FILA_CABECERA, "Deportista", "Fecha", "Semanas desde 1.er test", "Marca (s)", "Marca",
                "Diferencia vs 1.er test", "Marca ajustada (recta)");
        int f = FILA_CABECERA + 1;
        List<int[]> bloques = new ArrayList<>();   // {indiceAnalisis, primeraFila, ultimaFila}
        for (int i = 0; i < analisis.size(); i++) {
            AnalisisDeportista a = analisis.get(i);
            if (a.getPruebas().isEmpty()) continue;
            int primera = f;
            LocalDate primerTest = a.getPruebas().get(0).getFecha();
            for (PruebaRendimiento p : a.getPruebas()) {
                Row r = fila(h, f);
                double x = CalculadoraIndicadores.semanasDesde(primerTest, p.getFecha());
                celda(r, 0, a.getDeportista().getNombre(), est.texto);
                celda(r, 1, p.getFecha(), est.fecha);
                celda(r, 2, x, est.decimal2);
                celda(r, 3, p.getMarcaSeg(), est.segundos);
                celda(r, 4, Formato.marca(p.getMarcaSeg()), est.textoCentrado);
                Cell dif = r.createCell(5);
                dif.setCellFormula("D" + (f + 1) + "-D" + (primera + 1));   // fórmula de Excel
                dif.setCellStyle(est.segundos);
                if (a.getRegresion() == null) celda(r, 6, "-", est.textoCentrado);
                else celda(r, 6, a.getRegresion().estimar(x), est.decimal2);
                f++;
            }
            bloques.add(new int[]{i, primera, f - 1});
        }
        int ultima = f - 1;
        cerrarTabla(h, ultima, 7);
        if (ultima > FILA_CABECERA) colorearSigno(h, new CellRangeAddress(FILA_CABECERA + 1, ultima, 5, 5));

        // Resumen de la recta y predicción
        f += 2;
        celdaCombinada(h, f++, 0, 6, "Recta ajustada y predicción", est.seccion);
        cabecera(h, f++, "Deportista", "a (s)", "b (s/semana)", "R²", "Predicción próx. semana (s)",
                "Predicción", "Aviso");
        for (AnalisisDeportista a : analisis) {
            Row r = fila(h, f++);
            celda(r, 0, a.getDeportista().getNombre(), est.texto);
            ResultadoRegresion rg = a.getRegresion();
            if (rg == null) {
                for (int c = 1; c <= 5; c++) celda(r, c, "-", est.textoCentrado);
                celda(r, 6, "Datos insuficientes (mínimo 2 tests en fechas distintas)", est.texto);
            } else {
                celda(r, 1, rg.a(), est.decimal2);
                celda(r, 2, rg.b(), est.decimal2);
                if (rg.r2() == null) celda(r, 3, "no definido", est.textoCentrado);
                else celda(r, 3, rg.r2(), est.decimal2);
                celda(r, 4, rg.prediccion(), est.segundos);
                celda(r, 5, Formato.marca(rg.prediccion()), est.textoCentrado);
                celda(r, 6, rg.esPocoFiable() ? "Solo 2 tests: tendencia poco fiable. Extrapolación."
                        : "Extrapolación, no garantía de rendimiento.", est.texto);
            }
        }
        ajustarColumnas(h, 7);
        h.createFreezePane(0, FILA_CABECERA + 1);

        // Un gráfico por deportista: marcas reales frente a la recta ajustada
        int filaGrafico = FILA_CABECERA;
        for (int[] b : bloques) {
            AnalisisDeportista a = analisis.get(b[0]);
            if (a.getRegresion() == null) continue;
            graficoMarcas(h, a, b[1], b[2], 8, filaGrafico, 16, filaGrafico + 18);
            filaGrafico += 20;
        }
    }

    // ================================================================== Gráficos (XDDF)

    /** Gráfico de barras verticales o de líneas con una o varias series sobre unas categorías de texto. */
    private void graficoCategorias(XSSFSheet hoja, String titulo, String ejeX, String ejeY,
                                   CellRangeAddress categorias, List<String> nombres, List<CellRangeAddress> valores,
                                   int col1, int fila1, int col2, int fila2, boolean lineas) {
        XSSFDrawing drawing = hoja.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, col1, fila1, col2, fila2);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText(titulo);
        chart.setTitleOverlay(false);
        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.BOTTOM);

        XDDFCategoryAxis bottomAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        bottomAxis.setTitle(ejeX);
        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setTitle(ejeY);
        leftAxis.setCrosses(AxisCrosses.AUTO_ZERO);

        XDDFDataSource<String> cats = XDDFDataSourcesFactory.fromStringCellRange(hoja, categorias);
        XDDFChartData dataChart = chart.createData(lineas ? ChartTypes.LINE : ChartTypes.BAR, bottomAxis, leftAxis);
        List<XDDFChartData.Series> series = new ArrayList<>();
        for (int i = 0; i < valores.size(); i++) {
            XDDFNumericalDataSource<Double> vals = XDDFDataSourcesFactory.fromNumericCellRange(hoja, valores.get(i));
            XDDFChartData.Series serie = dataChart.addSeries(cats, vals);
            serie.setTitle(nombres.get(i), null);
            series.add(serie);
        }
        if (!lineas) {
            ((XDDFBarChartData) dataChart).setBarDirection(BarDirection.COL);
            leftAxis.setCrossBetween(AxisCrossBetween.BETWEEN);
        }
        chart.plot(dataChart);
        // POI 4.1.2 crea las series sin color: algunos programas (LibreOffice) no las dibujan
        for (int i = 0; i < series.size(); i++) {
            colorearSerie(series.get(i), COLORES[i % COLORES.length], !lineas);
        }
    }

    private static final PresetColor[] COLORES = {
            PresetColor.ROYAL_BLUE, PresetColor.DARK_ORANGE, PresetColor.SEA_GREEN, PresetColor.PURPLE};

    /** Asigna color de relleno (barras) o de línea (líneas) a una serie. */
    private void colorearSerie(XDDFChartData.Series serie, PresetColor color, boolean relleno) {
        XDDFSolidFillProperties solido = new XDDFSolidFillProperties(XDDFColor.from(color));
        XDDFShapeProperties propiedades = serie.getShapeProperties();
        if (propiedades == null) propiedades = new XDDFShapeProperties();
        if (relleno) {
            propiedades.setFillProperties(solido);
        } else {
            XDDFLineProperties linea = new XDDFLineProperties();
            linea.setFillProperties(solido);
            propiedades.setLineProperties(linea);
        }
        serie.setShapeProperties(propiedades);
    }

    /** Dispersión: marcas reales (solo puntos) y recta ajustada (solo línea). */
    private void graficoMarcas(XSSFSheet hoja, AnalisisDeportista a, int primera, int ultima,
                               int col1, int fila1, int col2, int fila2) {
        XSSFDrawing drawing = hoja.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, col1, fila1, col2, fila2);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Evolución 5 km - " + a.getDeportista().getNombre());
        chart.setTitleOverlay(false);
        chart.getOrAddLegend().setPosition(LegendPosition.BOTTOM);

        XDDFValueAxis bottomAxis = chart.createValueAxis(AxisPosition.BOTTOM);
        bottomAxis.setTitle("Semanas desde el primer test");
        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setTitle("Marca (s)");
        leftAxis.setCrosses(AxisCrosses.AUTO_ZERO);
        int min = a.getPruebas().stream().mapToInt(PruebaRendimiento::getMarcaSeg).min().getAsInt();
        int max = a.getPruebas().stream().mapToInt(PruebaRendimiento::getMarcaSeg).max().getAsInt();
        leftAxis.setMinimum(Math.floor((min - 10) / 10.0) * 10);
        leftAxis.setMaximum(Math.ceil((max + 10) / 10.0) * 10);

        XDDFNumericalDataSource<Double> xs = XDDFDataSourcesFactory.fromNumericCellRange(hoja,
                new CellRangeAddress(primera, ultima, 2, 2));
        XDDFNumericalDataSource<Double> reales = XDDFDataSourcesFactory.fromNumericCellRange(hoja,
                new CellRangeAddress(primera, ultima, 3, 3));
        XDDFNumericalDataSource<Double> ajustadas = XDDFDataSourcesFactory.fromNumericCellRange(hoja,
                new CellRangeAddress(primera, ultima, 6, 6));

        XDDFScatterChartData data = (XDDFScatterChartData) chart.createData(ChartTypes.SCATTER, bottomAxis, leftAxis);
        XDDFScatterChartData.Series serieReal = (XDDFScatterChartData.Series) data.addSeries(xs, reales);
        serieReal.setTitle("Marca real", null);
        serieReal.setSmooth(false);
        serieReal.setMarkerStyle(MarkerStyle.CIRCLE);
        XDDFScatterChartData.Series serieRecta = (XDDFScatterChartData.Series) data.addSeries(xs, ajustadas);
        serieRecta.setTitle("Recta ajustada", null);
        serieRecta.setSmooth(false);
        serieRecta.setMarkerStyle(MarkerStyle.NONE);
        chart.plot(data);

        // La serie real se muestra solo con puntos (sin línea)
        XDDFLineProperties sinLinea = new XDDFLineProperties();
        sinLinea.setFillProperties(new XDDFNoFillProperties());
        XDDFShapeProperties propiedades = serieReal.getShapeProperties();
        if (propiedades == null) propiedades = new XDDFShapeProperties();
        propiedades.setLineProperties(sinLinea);
        serieReal.setShapeProperties(propiedades);
        colorearSerie(serieRecta, PresetColor.DARK_ORANGE, false);
    }

    // ================================================================== Utilidades de celdas

    private void titulo(XSSFSheet h, String texto, String sub, int columnas) {
        celdaCombinada(h, 0, 0, Math.max(columnas - 1, 1), texto, est.titulo);
        h.getRow(0).setHeightInPoints(28);
        celdaCombinada(h, 1, 0, Math.max(columnas - 1, 1), sub, est.subtitulo);
    }

    private void cabecera(XSSFSheet h, int f, String... textos) {
        Row r = fila(h, f);
        r.setHeightInPoints(32);
        for (int i = 0; i < textos.length; i++) celda(r, i, textos[i], est.cabecera);
    }

    /** Inmoviliza la cabecera, activa el filtro y ajusta anchos. */
    private void cerrarTabla(XSSFSheet h, int ultimaFila, int columnas) {
        h.createFreezePane(0, FILA_CABECERA + 1);
        h.setAutoFilter(new CellRangeAddress(FILA_CABECERA, Math.max(ultimaFila, FILA_CABECERA), 0, columnas - 1));
        ajustarColumnas(h, columnas);
    }

    private void ajustarColumnas(XSSFSheet h, int columnas) {
        for (int c = 0; c < columnas; c++) {
            h.autoSizeColumn(c);
            int ancho = h.getColumnWidth(c) + 3 * 256;    // margen para la flecha del filtro
            h.setColumnWidth(c, Math.max(11 * 256, Math.min(ancho, 45 * 256)));
        }
    }

    /** Verde si el valor es negativo (mejora) y rojo claro si es positivo (empeora). */
    private void colorearSigno(XSSFSheet h, CellRangeAddress rango) {
        if (rango.getLastRow() < rango.getFirstRow()) return;
        SheetConditionalFormatting scf = h.getSheetConditionalFormatting();
        ConditionalFormattingRule mejora = scf.createConditionalFormattingRule(ComparisonOperator.LT, "0");
        PatternFormatting verde = mejora.createPatternFormatting();
        verde.setFillBackgroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        verde.setFillPattern(PatternFormatting.SOLID_FOREGROUND);
        ConditionalFormattingRule empeora = scf.createConditionalFormattingRule(ComparisonOperator.GT, "0");
        PatternFormatting rojo = empeora.createPatternFormatting();
        rojo.setFillBackgroundColor(IndexedColors.ROSE.getIndex());
        rojo.setFillPattern(PatternFormatting.SOLID_FOREGROUND);
        scf.addConditionalFormatting(new CellRangeAddress[]{rango}, mejora, empeora);
    }

    private Row fila(XSSFSheet h, int indice) {
        Row r = h.getRow(indice);
        return r != null ? r : h.createRow(indice);
    }

    private void celda(Row r, int col, Object valor, CellStyle estilo) {
        Cell c = r.createCell(col);
        if (valor == null) {
            c.setCellValue("-");
        } else if (valor instanceof String) {
            c.setCellValue((String) valor);
        } else if (valor instanceof Number) {
            c.setCellValue(((Number) valor).doubleValue());
        } else if (valor instanceof LocalDate) {
            c.setCellValue(java.sql.Date.valueOf((LocalDate) valor));
        } else {
            c.setCellValue(valor.toString());
        }
        c.setCellStyle(estilo);
    }

    private void celdaCombinada(XSSFSheet h, int f, int c1, int c2, String texto, CellStyle estilo) {
        celda(fila(h, f), c1, texto, estilo);
        h.addMergedRegion(new CellRangeAddress(f, f, c1, c2));
    }

    private void celdaCombinadaVacia(XSSFSheet h, int f, int c1, int c2) {
        Row r = fila(h, f);
        for (int c = c1 + 1; c <= c2; c++) celda(r, c, "", est.etiqueta);
        h.addMergedRegion(new CellRangeAddress(f, f, c1, c2));
    }
}
