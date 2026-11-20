package com.club.rendimiento.informe;

import com.club.rendimiento.util.Rutas;
import com.club.rendimiento.calculo.AnalisisDeportista;
import com.club.rendimiento.calculo.ResultadoRegresion;
import com.club.rendimiento.calculo.ResumenEstadistico;
import com.club.rendimiento.calculo.SemanaEntrenamiento;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.PruebaRendimiento;
import com.club.rendimiento.util.Formato;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 * Dibuja el informe PDF con Apache PDFBox 3.0.1. Recibe los datos ya calculados (DatosInforme).
 *
 * Sistema de coordenadas: (0,0) en la esquina inferior izquierda. La variable 'y' es la posición
 * vertical del cursor: cada elemento baja el cursor y, si no cabe, se crea una página nueva.
 */
public class GeneradorPDF {

    public enum Alineacion { IZQUIERDA, CENTRO, DERECHA }

    // --- Página y márgenes (A4 = 595 x 842 pt)
    private static final PDRectangle TAMANO = PDRectangle.A4;
    private static final float ANCHO = TAMANO.getWidth();
    private static final float ALTO = TAMANO.getHeight();
    private static final float MARGEN = 50f;
    private static final float Y_INICIO = ALTO - 90f;   // debajo del encabezado
    private static final float Y_MINIMO = 70f;          // encima del pie de página

    // --- Colores corporativos
    private static final Color AZUL = new Color(11, 61, 145);
    private static final Color AZUL_CLARO = new Color(233, 240, 251);
    private static final Color NARANJA = new Color(232, 106, 26);
    private static final Color GRIS_OSCURO = new Color(45, 45, 45);
    private static final Color GRIS = new Color(115, 115, 115);
    private static final Color GRIS_CLARO = new Color(242, 244, 247);
    private static final Color LINEA = new Color(200, 200, 200);

    // --- Tipografía
    private static final String FUENTE_NORMAL = "fuentes/LiberationSans-Regular.ttf";
    private static final String FUENTE_NEGRITA = "fuentes/LiberationSans-Bold.ttf";
    private static final String FUENTE_CURSIVA = "fuentes/LiberationSans-Italic.ttf";

    private PDDocument documento;
    private PDPageContentStream contenido;
    private float y;
    private PDFont normal;
    private PDFont negrita;
    private PDFont cursiva;
    private PDImageXObject logo;
    private DatosInforme datos;

    public void generar(DatosInforme datos, File destino) throws IOException {
        this.datos = datos;
        try (PDDocument doc = new PDDocument()) {
            documento = doc;
            cargarFuentes();
            logo = cargarImagen(datos.getRutaLogo());
            try {
                portada();
                nuevaPagina();
                seccionResumen();
                nuevaPagina();
                seccionEntrenamiento();
                nuevaPagina();
                seccionRendimiento();
                nuevaPagina();
                seccionInterpretacion();
            } finally {
                cerrarContenido();
            }
            encabezadosYPies();
            doc.save(destino);
        }
    }

    // ================================================================== Secciones

    private void portada() throws IOException {
        PDPage pagina = new PDPage(TAMANO);
        documento.addPage(pagina);
        contenido = new PDPageContentStream(documento, pagina);
        Deportista d = datos.getAnalisis().getDeportista();

        // Banda superior con logotipo y nombre del club
        rectangulo(0, ALTO - 190, ANCHO, 190, AZUL);
        rectangulo(0, ALTO - 196, ANCHO, 6, NARANJA);
        float xTexto = MARGEN;
        if (logo != null) {
            dibujarImagen(logo, MARGEN, ALTO - 35, 120, 120, false);
            xTexto = MARGEN + 140;
        }
        escribir(datos.getNombreClub(), negrita, 24, Color.WHITE, xTexto, ALTO - 95);
        escribir("Centro de Rendimiento Deportivo", normal, 13, Color.WHITE, xTexto, ALTO - 118);

        // Título y deportista
        escribirAlineado("Informe de rendimiento", negrita, 32, AZUL, Alineacion.CENTRO, 0, ANCHO, ALTO - 262);
        escribirAlineado(d.getNombre(), negrita, 20, GRIS_OSCURO, Alineacion.CENTRO, 0, ANCHO, ALTO - 295);

        // Fotografía (o imagen genérica si no hay)
        PDImageXObject foto = cargarImagen(datos.getRutaFoto());
        String pie = "Fotografía de " + d.getNombre();
        if (foto == null) {
            foto = cargarImagen(datos.getRutaImagenGenerica());
            pie = "Imagen genérica de atletismo (no hay fotografía individual)";
        }
        float cajaAncho = 300, cajaAlto = 240, yFoto = ALTO - 325;
        if (foto != null) {
            float[] tam = dibujarImagen(foto, (ANCHO - cajaAncho) / 2, yFoto, cajaAncho, cajaAlto, true);
            float xMarco = (ANCHO - tam[0]) / 2;
            marco(xMarco - 3, yFoto - tam[1] - 3, tam[0] + 6, tam[1] + 6, LINEA);
            escribirAlineado(pie, cursiva, 9, GRIS, Alineacion.CENTRO, 0, ANCHO, yFoto - tam[1] - 18);
        } else {
            escribirAlineado("Sin imagen disponible", cursiva, 10, GRIS, Alineacion.CENTRO, 0, ANCHO, yFoto - 100);
        }

        // Ficha del deportista
        float yFicha = yFoto - cajaAlto - 45;
        String[][] ficha = {
                {"Categoría", d.getCategoria()},
                {"Objetivo deportivo", d.getObjetivo()},
                {"Periodo analizado", Formato.fecha(datos.getAnalisis().getDesde()) + " - "
                        + Formato.fecha(datos.getAnalisis().getHasta())},
                {"Fecha de generación", Formato.fecha(datos.getFechaGeneracion())}
        };
        float xFicha = MARGEN + 40, anchoFicha = ANCHO - 2 * xFicha, altoFila = 24;
        rectangulo(xFicha, yFicha - altoFila * ficha.length, anchoFicha, altoFila * ficha.length, GRIS_CLARO);
        rectangulo(xFicha, yFicha - altoFila * ficha.length, 4, altoFila * ficha.length, NARANJA);
        for (int i = 0; i < ficha.length; i++) {
            float yLinea = yFicha - altoFila * (i + 1) + 8;
            escribir(ficha[i][0], negrita, 11, AZUL, xFicha + 18, yLinea);
            escribir(recortar(ficha[i][1], normal, 11, anchoFicha - 180), normal, 11, GRIS_OSCURO, xFicha + 165, yLinea);
        }
    }

    private void seccionResumen() throws IOException {
        AnalisisDeportista a = datos.getAnalisis();
        tituloSeccion("1", "Resumen del periodo");
        parrafo(datos.getTextoResumen(), normal, 11, GRIS_OSCURO, Alineacion.IZQUIERDA);
        espacio(6);
        tarjetas(new String[][]{
                {String.valueOf(a.getNumSesiones()), "sesiones"},
                {Formato.num(a.getKmTotales(), 1), "kilómetros"},
                {Formato.duracion(a.getMinutosTotales()), "tiempo total"},
                {Formato.num(a.getCargaTotal(), 0), "carga (UA)"},
                {a.getMejorMarca() == null ? "-" : Formato.marca(a.getMejorMarca()), "mejor 5 km"}
        });
        cuadroDestacado("Resumen ejecutivo", datos.getResumenEjecutivo());

        subtitulo("Estadística descriptiva");
        List<String[]> filas = new ArrayList<>();
        filas.add(filaEstadistica("Carga semanal (UA)", a.getEstCargaSemanal(), 0));
        filas.add(filaEstadistica("Distancia por sesión (km)", a.getEstDistanciaSesion(), 2));
        tabla(new String[]{"Serie", "n", "Media", "Mediana", "Mínimo", "Máximo", "Desv. típ.", "CV"},
                new float[]{2.6f, 0.6f, 1, 1, 1, 1, 1, 0.9f},
                new boolean[]{false, true, true, true, true, true, true, true},
                filas,
                "Carga semanal sobre semanas completas; distancia sobre sesiones con km > 0. "
                        + "Desviación típica poblacional. CV = desviación / media × 100.");
    }

    private String[] filaEstadistica(String nombre, ResumenEstadistico e, int dec) {
        if (e == null) return new String[]{nombre, "0", "-", "-", "-", "-", "-", "-"};
        return new String[]{nombre, String.valueOf(e.n()), Formato.num(e.media(), dec), Formato.num(e.mediana(), dec),
                Formato.num(e.minimo(), dec), Formato.num(e.maximo(), dec), Formato.num(e.desviacion(), dec),
                e.cv() == null ? "n.d." : Formato.num(e.cv(), 1) + " %"};
    }

    private void seccionEntrenamiento() throws IOException {
        AnalisisDeportista a = datos.getAnalisis();
        tituloSeccion("2", "Entrenamiento semanal");
        parrafo("Resumen por semanas de lunes a domingo. La media móvil se calcula con la semana actual y las dos "
                + "anteriores, solo cuando las tres están completas dentro del periodo.",
                normal, 10.5f, GRIS_OSCURO, Alineacion.IZQUIERDA);

        List<String[]> filas = new ArrayList<>();
        for (SemanaEntrenamiento s : a.getSemanas()) {
            String mono;
            if (!s.isCompleta()) mono = "-";
            else mono = s.getMonotonia() == null ? "n.d." : Formato.num(s.getMonotonia(), 2);
            filas.add(new String[]{
                    s.getRango() + (s.isCompleta() ? "" : " *"),
                    String.valueOf(s.getSesiones()),
                    Formato.num(s.getKm(), 1),
                    String.valueOf(s.getMinutos()),
                    Formato.num(s.getCarga(), 0),
                    s.getMediaMovil() == null ? "datos insuf." : Formato.num(s.getMediaMovil(), 0),
                    mono});
        }
        tabla(new String[]{"Semana", "Sesiones", "Km", "Minutos", "Carga (UA)", "Media móvil", "Monotonía"},
                new float[]{1.7f, 0.9f, 0.9f, 0.9f, 1.1f, 1.1f, 1f},
                new boolean[]{false, true, true, true, true, true, true},
                filas,
                "* Semana incompleta dentro del periodo. n.d.: monotonía no definida (desviación diaria igual a 0).");
        if (!a.hayMediaMovil()) {
            parrafo("No hay tres semanas completas consecutivas: la media móvil no puede calcularse (datos insuficientes).",
                    cursiva, 10, GRIS, Alineacion.IZQUIERDA);
        }
        imagenEnFlujo(datos.getGraficoCarga(), 245,
                "Figura 1. Carga semanal (barras) y media móvil de 3 semanas (línea).");
    }

    private void seccionRendimiento() throws IOException {
        AnalisisDeportista a = datos.getAnalisis();
        tituloSeccion("3", "Rendimiento en 5 km");
        if (a.getPruebas().isEmpty()) {
            parrafo("No hay tests de 5 km en el periodo seleccionado.", normal, 11, GRIS_OSCURO, Alineacion.IZQUIERDA);
            return;
        }
        List<String[]> filas = new ArrayList<>();
        int n = 1;
        for (PruebaRendimiento p : a.getPruebas()) {
            filas.add(new String[]{String.valueOf(n++), Formato.fecha(p.getFecha()), Formato.marca(p.getMarcaSeg()),
                    String.valueOf(p.getMarcaSeg()), Formato.diferencia(a.diferenciaConPrimerTest(p))});
        }
        tabla(new String[]{"Nº", "Fecha", "Marca", "Marca (s)", "Diferencia vs 1.er test"},
                new float[]{0.5f, 1.3f, 1f, 1f, 1.6f},
                new boolean[]{true, false, true, true, true},
                filas,
                "Diferencia negativa = el test fue más rápido que el primero del periodo.");

        ResultadoRegresion r = a.getRegresion();
        imagenEnFlujo(datos.getGraficoMarcas(), 245, r == null
                ? "Figura 2. Evolución de la marca en 5 km."
                : "Figura 2. Evolución de la marca y recta de regresión (línea discontinua).");
        if (r == null) {
            parrafo("Con menos de dos tests en fechas distintas no se puede ajustar una recta de regresión.",
                    cursiva, 10, GRIS, Alineacion.IZQUIERDA);
        } else {
            String r2 = r.r2() == null ? "no definido (todas las marcas iguales)"
                    : Formato.num(r.r2(), 3) + (r.esPocoFiable() ? " (solo 2 tests: no informativo)" : "");
            cuadroDestacado("Recta de regresión  y = a + b·x",
                    "a = " + Formato.num(r.a(), 1) + " s;  b = " + Formato.num(r.b(), 2) + " s/semana;  R² = " + r2
                            + ". x son las semanas desde el primer test. Estimación para la semana siguiente: "
                            + Formato.marca(r.prediccion()) + " (" + Formato.num(r.prediccion(), 0)
                            + " s). Es una extrapolación, no una garantía de rendimiento.");
        }
    }

    private void seccionInterpretacion() throws IOException {
        tituloSeccion("4", "Interpretación");
        for (String comentario : datos.getInterpretacion()) {
            int dosPuntos = comentario.indexOf(": ");
            if (dosPuntos > 0 && dosPuntos < 20) {
                String cuerpo = comentario.substring(dosPuntos + 2);
                subtitulo(comentario.substring(0, dosPuntos));
                parrafo(Character.toUpperCase(cuerpo.charAt(0)) + cuerpo.substring(1),
                        normal, 10.5f, GRIS_OSCURO, Alineacion.IZQUIERDA);
            } else {
                parrafo(comentario, normal, 10.5f, GRIS_OSCURO, Alineacion.IZQUIERDA);
            }
        }
        espacio(4);
        subtitulo("Limitaciones de los indicadores");
        vinetas(datos.getLimitaciones());
        espacio(12);
        parrafo("Informe generado automáticamente a partir de los registros del club. Los indicadores son "
                + "herramientas didácticas de análisis de datos y no constituyen diagnósticos médicos ni "
                + "recomendaciones individualizadas de entrenamiento.", cursiva, 9, GRIS, Alineacion.CENTRO);
    }

    // ================================================================== Encabezado y pie

    /** Se dibujan al final porque el pie necesita el número total de páginas. */
    private void encabezadosYPies() throws IOException {
        int total = documento.getNumberOfPages();
        String nombre = datos.getAnalisis().getDeportista().getNombre();
        for (int i = 0; i < total; i++) {
            PDPage pagina = documento.getPage(i);
            try (PDPageContentStream cs = new PDPageContentStream(documento, pagina,
                    PDPageContentStream.AppendMode.APPEND, true, true)) {
                contenido = cs;
                if (i > 0) {
                    float xTexto = MARGEN;
                    if (logo != null) {
                        dibujarImagen(logo, MARGEN, ALTO - 28, 28, 28, false);
                        xTexto = MARGEN + 36;
                    }
                    escribir(datos.getNombreClub(), negrita, 10, AZUL, xTexto, ALTO - 47);
                    escribirAlineado("Informe de rendimiento · " + nombre, normal, 9, GRIS, Alineacion.DERECHA,
                            MARGEN, ANCHO - 2 * MARGEN, ALTO - 47);
                    linea(MARGEN, ALTO - 62, ANCHO - MARGEN, ALTO - 62, LINEA, 0.8f);
                }
                linea(MARGEN, 52, ANCHO - MARGEN, 52, LINEA, 0.8f);
                escribir("Generado el " + Formato.fecha(datos.getFechaGeneracion()), normal, 8.5f, GRIS, MARGEN, 38);
                escribirAlineado("Uso didáctico", cursiva, 8.5f, GRIS, Alineacion.CENTRO, MARGEN, ANCHO - 2 * MARGEN, 38);
                escribirAlineado("Página " + (i + 1) + " de " + total, normal, 8.5f, GRIS, Alineacion.DERECHA,
                        MARGEN, ANCHO - 2 * MARGEN, 38);
            }
        }
        contenido = null;
    }

    // ================================================================== Páginas y cursor

    private void nuevaPagina() throws IOException {
        cerrarContenido();
        PDPage pagina = new PDPage(TAMANO);
        documento.addPage(pagina);
        contenido = new PDPageContentStream(documento, pagina);
        y = Y_INICIO;
    }

    /** Si el elemento no cabe en lo que queda de página, salta a una página nueva. */
    private void asegurarEspacio(float alto) throws IOException {
        if (y - alto < Y_MINIMO) nuevaPagina();
    }

    private void cerrarContenido() throws IOException {
        if (contenido != null) {
            contenido.close();
            contenido = null;
        }
    }

    private void espacio(float puntos) {
        y -= puntos;
    }

    // ================================================================== Texto

    private void cargarFuentes() throws IOException {
        normal = cargarFuente(FUENTE_NORMAL, Standard14Fonts.FontName.HELVETICA);
        negrita = cargarFuente(FUENTE_NEGRITA, Standard14Fonts.FontName.HELVETICA_BOLD);
        cursiva = cargarFuente(FUENTE_CURSIVA, Standard14Fonts.FontName.HELVETICA_OBLIQUE);
    }

    /** Carga el .ttf del proyecto; si no está, usa la fuente estándar equivalente para no bloquear el informe. */
    private PDFont cargarFuente(String ruta, Standard14Fonts.FontName alternativa) throws IOException {
        File f = Rutas.archivo(ruta);
        if (f.isFile()) {
            return PDType0Font.load(documento, f);
        }
        return new PDType1Font(alternativa);
    }

    private void escribir(String texto, PDFont fuente, float tamano, Color color, float x, float yBase)
            throws IOException {
        contenido.beginText();
        contenido.setFont(fuente, tamano);
        contenido.setNonStrokingColor(color);
        contenido.newLineAtOffset(x, yBase);
        contenido.showText(limpiar(texto, fuente));
        contenido.endText();
    }

    private void escribirAlineado(String texto, PDFont fuente, float tamano, Color color, Alineacion al,
                                  float xCaja, float anchoCaja, float yBase) throws IOException {
        float w = anchoTexto(texto, fuente, tamano);
        float x = switch (al) {
            case IZQUIERDA -> xCaja;
            case CENTRO -> xCaja + (anchoCaja - w) / 2;
            case DERECHA -> xCaja + anchoCaja - w;
        };
        escribir(texto, fuente, tamano, color, x, yBase);
    }

    private float anchoTexto(String texto, PDFont fuente, float tamano) throws IOException {
        return fuente.getStringWidth(limpiar(texto, fuente)) / 1000f * tamano;
    }

    /** Párrafo con ajuste de línea automático y salto de página si hace falta. */
    private void parrafo(String texto, PDFont fuente, float tamano, Color color, Alineacion al) throws IOException {
        float interlineado = tamano * 1.45f;
        for (String lineaTexto : partirEnLineas(texto, fuente, tamano, ANCHO - 2 * MARGEN)) {
            asegurarEspacio(interlineado);
            y -= interlineado;
            escribirAlineado(lineaTexto, fuente, tamano, color, al, MARGEN, ANCHO - 2 * MARGEN, y);
        }
        y -= tamano * 0.7f;
    }

    private void tituloSeccion(String numero, String texto) throws IOException {
        asegurarEspacio(60);
        y -= 24;
        escribir(numero + ".  " + texto, negrita, 20, AZUL, MARGEN, y);
        y -= 10;
        rectangulo(MARGEN, y, 70, 3, NARANJA);
        y -= 12;
    }

    private void subtitulo(String texto) throws IOException {
        asegurarEspacio(40);
        y -= 20;
        escribir(texto, negrita, 13, GRIS_OSCURO, MARGEN, y);
        y -= 4;
    }

    private void vinetas(List<String> elementos) throws IOException {
        float tamano = 10.5f, interlineado = tamano * 1.45f, sangria = 16;
        for (String e : elementos) {
            List<String> lineas = partirEnLineas(e, normal, tamano, ANCHO - 2 * MARGEN - sangria);
            for (int i = 0; i < lineas.size(); i++) {
                asegurarEspacio(interlineado);
                y -= interlineado;
                if (i == 0) escribir("•", negrita, tamano, NARANJA, MARGEN + 3, y);
                escribir(lineas.get(i), normal, tamano, GRIS_OSCURO, MARGEN + sangria, y);
            }
            y -= 3;
        }
    }

    /** Ajuste de línea por palabras según el ancho real del texto en la fuente. */
    private List<String> partirEnLineas(String texto, PDFont fuente, float tamano, float anchoMax) throws IOException {
        List<String> lineas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palabra : limpiar(texto, fuente).split(" ")) {
            if (palabra.isEmpty()) continue;
            String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
            if (anchoTexto(prueba, fuente, tamano) <= anchoMax) {
                actual = new StringBuilder(prueba);
            } else {
                if (actual.length() > 0) lineas.add(actual.toString());
                actual = new StringBuilder(recortar(palabra, fuente, tamano, anchoMax));
            }
        }
        if (actual.length() > 0) lineas.add(actual.toString());
        return lineas;
    }

    /** Recorta un texto con "…" para que no se salga de su celda. */
    private String recortar(String texto, PDFont fuente, float tamano, float anchoMax) throws IOException {
        String t = limpiar(texto, fuente);
        if (anchoTexto(t, fuente, tamano) <= anchoMax) return t;
        while (t.length() > 1 && anchoTexto(t + "…", fuente, tamano) > anchoMax) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "…";
    }

    /** Sustituye saltos de línea y caracteres que la fuente no puede representar. */
    private String limpiar(String texto, PDFont fuente) {
        if (texto == null) return "";
        String s = texto.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
        StringBuilder sb = new StringBuilder();
        s.codePoints().forEach(cp -> {
            String c = new String(Character.toChars(cp));
            try {
                fuente.encode(c);
                sb.append(c);
            } catch (IOException | IllegalArgumentException e) {
                sb.append('?');
            }
        });
        return sb.toString();
    }

    // ================================================================== Tablas

    /**
     * Tabla con cabecera diferenciada, filas alternas, bordes y números alineados a la derecha.
     * Si no cabe, continúa en una página nueva repitiendo la cabecera.
     */
    private void tabla(String[] cabeceras, float[] proporciones, boolean[] numerica, List<String[]> filas, String pie)
            throws IOException {
        float anchoTotal = ANCHO - 2 * MARGEN;
        float suma = 0;
        for (float p : proporciones) suma += p;
        float[] anchos = new float[proporciones.length];
        for (int i = 0; i < anchos.length; i++) anchos[i] = proporciones[i] / suma * anchoTotal;

        float altoFila = 19, tamano = 9.5f;
        asegurarEspacio(24 + altoFila * Math.min(3, Math.max(1, filas.size())));
        y -= 6;
        cabeceraTabla(cabeceras, anchos, numerica);
        for (int i = 0; i < filas.size(); i++) {
            if (y - altoFila < Y_MINIMO) {
                nuevaPagina();
                cabeceraTabla(cabeceras, anchos, numerica);
            }
            float yFila = y - altoFila;
            if (i % 2 == 1) rectangulo(MARGEN, yFila, anchoTotal, altoFila, GRIS_CLARO);
            float x = MARGEN;
            for (int c = 0; c < anchos.length; c++) {
                String t = recortar(filas.get(i)[c], normal, tamano, anchos[c] - 10);
                escribirAlineado(t, normal, tamano, GRIS_OSCURO,
                        numerica[c] ? Alineacion.DERECHA : Alineacion.IZQUIERDA, x + 5, anchos[c] - 10, yFila + 6);
                x += anchos[c];
            }
            bordesFila(yFila, altoFila, anchos);
            y = yFila;
        }
        if (pie != null) {
            List<String> lineas = partirEnLineas(pie, cursiva, 8.5f, anchoTotal);
            for (String l : lineas) {
                asegurarEspacio(12);
                y -= 12;
                escribir(l, cursiva, 8.5f, GRIS, MARGEN, y);
            }
        }
        y -= 12;
    }

    private void cabeceraTabla(String[] cabeceras, float[] anchos, boolean[] numerica) throws IOException {
        float alto = 22, tamano = 9.5f;
        float total = 0;
        for (float a : anchos) total += a;
        float yFila = y - alto;
        rectangulo(MARGEN, yFila, total, alto, AZUL);
        float x = MARGEN;
        for (int c = 0; c < anchos.length; c++) {
            String t = recortar(cabeceras[c], negrita, tamano, anchos[c] - 10);
            escribirAlineado(t, negrita, tamano, Color.WHITE,
                    numerica[c] ? Alineacion.DERECHA : Alineacion.IZQUIERDA, x + 5, anchos[c] - 10, yFila + 7);
            x += anchos[c];
        }
        y = yFila;
    }

    private void bordesFila(float yFila, float alto, float[] anchos) throws IOException {
        float x = MARGEN, total = 0;
        for (float a : anchos) total += a;
        linea(MARGEN, yFila, MARGEN + total, yFila, LINEA, 0.5f);
        linea(MARGEN, yFila, MARGEN, yFila + alto, LINEA, 0.5f);
        for (float a : anchos) {
            x += a;
            linea(x, yFila, x, yFila + alto, LINEA, 0.5f);
        }
    }

    // ================================================================== Bloques visuales

    private void tarjetas(String[][] elementos) throws IOException {
        int n = elementos.length;
        float separacion = 10, alto = 62;
        float ancho = (ANCHO - 2 * MARGEN - separacion * (n - 1)) / n;
        asegurarEspacio(alto + 14);
        float yArriba = y - 6;
        for (int i = 0; i < n; i++) {
            float x = MARGEN + i * (ancho + separacion);
            rectangulo(x, yArriba - alto, ancho, alto, AZUL_CLARO);
            rectangulo(x, yArriba - 4, ancho, 4, NARANJA);
            String valor = recortar(elementos[i][0], negrita, 15, ancho - 8);
            escribirAlineado(valor, negrita, 15, AZUL, Alineacion.CENTRO, x, ancho, yArriba - 30);
            escribirAlineado(elementos[i][1], normal, 9, GRIS, Alineacion.CENTRO, x, ancho, yArriba - 48);
        }
        y = yArriba - alto - 14;
    }

    private void cuadroDestacado(String titulo, String texto) throws IOException {
        float anchoTotal = ANCHO - 2 * MARGEN, tamano = 10.5f, interlineado = 15;
        List<String> lineas = partirEnLineas(texto, normal, tamano, anchoTotal - 30);
        float alto = 30 + lineas.size() * interlineado + 4;
        asegurarEspacio(alto + 12);
        float yArriba = y - 4;
        rectangulo(MARGEN, yArriba - alto, anchoTotal, alto, AZUL_CLARO);
        rectangulo(MARGEN, yArriba - alto, 4, alto, AZUL);
        escribir(titulo, negrita, 11, AZUL, MARGEN + 15, yArriba - 18);
        float yLinea = yArriba - 34;
        for (String l : lineas) {
            escribir(l, normal, tamano, GRIS_OSCURO, MARGEN + 15, yLinea);
            yLinea -= interlineado;
        }
        y = yArriba - alto - 12;
    }

    // ================================================================== Imágenes

    /** Carga una imagen; si no existe o no es válida devuelve null (el informe sigue sin ella). */
    private PDImageXObject cargarImagen(String ruta) {
        if (ruta == null || !Rutas.archivo(ruta).isFile()) return null;
        try {
            return PDImageXObject.createFromFile(Rutas.ruta(ruta), documento);
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Dibuja la imagen dentro de una caja (maxAncho x maxAlto) con escala proporcional: nunca se deforma.
     * yArriba es el borde superior. Devuelve {ancho, alto} realmente dibujados.
     */
    private float[] dibujarImagen(PDImageXObject imagen, float x, float yArriba, float maxAncho, float maxAlto,
                                  boolean centrar) throws IOException {
        float ancho = imagen.getWidth();
        float alto = imagen.getHeight();
        float escala = Math.min(maxAncho / ancho, maxAlto / alto);
        float w = ancho * escala, h = alto * escala;
        float xDibujo = centrar ? x + (maxAncho - w) / 2 : x;
        contenido.drawImage(imagen, xDibujo, yArriba - h, w, h);
        return new float[]{w, h};
    }

    /** Imagen a todo el ancho útil (con alto máximo) seguida de un pie de figura. */
    private void imagenEnFlujo(File archivo, float altoMax, String pie) throws IOException {
        PDImageXObject imagen = archivo == null ? null : cargarImagen(archivo.getPath());
        if (imagen == null) {
            parrafo("[No se ha podido generar el gráfico]", cursiva, 10, GRIS, Alineacion.CENTRO);
            return;
        }
        float anchoMax = ANCHO - 2 * MARGEN;
        float escala = Math.min(anchoMax / imagen.getWidth(), altoMax / imagen.getHeight());
        float alto = imagen.getHeight() * escala;
        asegurarEspacio(alto + 30);
        y -= 6;
        dibujarImagen(imagen, MARGEN, y, anchoMax, altoMax, true);
        y -= alto + 14;
        escribirAlineado(pie, cursiva, 9, GRIS, Alineacion.CENTRO, MARGEN, anchoMax, y);
        y -= 10;
    }

    // ================================================================== Primitivas de dibujo

    private void rectangulo(float x, float yRect, float w, float h, Color relleno) throws IOException {
        contenido.setNonStrokingColor(relleno);
        contenido.addRect(x, yRect, w, h);
        contenido.fill();
    }

    private void marco(float x, float yRect, float w, float h, Color color) throws IOException {
        contenido.setStrokingColor(color);
        contenido.setLineWidth(1f);
        contenido.addRect(x, yRect, w, h);
        contenido.stroke();
    }

    private void linea(float x1, float y1, float x2, float y2, Color color, float grosor) throws IOException {
        contenido.setStrokingColor(color);
        contenido.setLineWidth(grosor);
        contenido.moveTo(x1, y1);
        contenido.lineTo(x2, y2);
        contenido.stroke();
    }
}
