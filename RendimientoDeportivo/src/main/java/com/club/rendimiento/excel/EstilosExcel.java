package com.club.rendimiento.excel;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * Estilos reutilizables del libro. Se crean una sola vez por libro (Excel limita el número de estilos).
 */
public class EstilosExcel {

    public final CellStyle titulo;
    public final CellStyle subtitulo;
    public final CellStyle seccion;
    public final CellStyle cabecera;
    public final CellStyle texto;
    public final CellStyle textoCentrado;
    public final CellStyle etiqueta;
    public final CellStyle nota;
    public final CellStyle entero;
    public final CellStyle decimal2;
    public final CellStyle km;
    public final CellStyle ua;
    public final CellStyle segundos;
    public final CellStyle porcentaje;
    public final CellStyle fecha;

    private final Workbook libro;
    private final DataFormat formatos;

    public EstilosExcel(Workbook libro) {
        this.libro = libro;
        this.formatos = libro.createDataFormat();

        titulo = libro.createCellStyle();
        titulo.setFont(fuente(18, true, IndexedColors.DARK_BLUE.getIndex(), false));
        titulo.setVerticalAlignment(VerticalAlignment.CENTER);

        subtitulo = libro.createCellStyle();
        subtitulo.setFont(fuente(11, false, IndexedColors.GREY_50_PERCENT.getIndex(), true));

        seccion = libro.createCellStyle();
        seccion.setFont(fuente(13, true, IndexedColors.DARK_BLUE.getIndex(), false));

        cabecera = conBordes();
        cabecera.setFont(fuente(11, true, IndexedColors.WHITE.getIndex(), false));
        cabecera.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        cabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cabecera.setAlignment(HorizontalAlignment.CENTER);
        cabecera.setVerticalAlignment(VerticalAlignment.CENTER);
        cabecera.setWrapText(true);

        texto = conBordes();
        textoCentrado = conBordes();
        textoCentrado.setAlignment(HorizontalAlignment.CENTER);

        etiqueta = conBordes();
        etiqueta.setFont(fuente(11, true, IndexedColors.BLACK.getIndex(), false));
        etiqueta.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        etiqueta.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        nota = libro.createCellStyle();
        nota.setFont(fuente(9, false, IndexedColors.GREY_50_PERCENT.getIndex(), true));

        entero = numerico("0");
        decimal2 = numerico("0.00");
        km = numerico("0.00 \"km\"");
        ua = numerico("#,##0 \"UA\"");
        segundos = numerico("0 \"s\"");
        porcentaje = numerico("0.0%");
        fecha = numerico("dd/mm/yyyy");
        fecha.setAlignment(HorizontalAlignment.CENTER);
    }

    private Font fuente(int tamano, boolean negrita, short color, boolean cursiva) {
        Font f = libro.createFont();
        f.setFontName("Calibri");
        f.setFontHeightInPoints((short) tamano);
        f.setBold(negrita);
        f.setItalic(cursiva);
        f.setColor(color);
        return f;
    }

    private CellStyle conBordes() {
        CellStyle s = libro.createCellStyle();
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        s.setTopBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        s.setBottomBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        s.setLeftBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        s.setRightBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        return s;
    }

    private CellStyle numerico(String formato) {
        CellStyle s = conBordes();
        s.setDataFormat(formatos.getFormat(formato));
        s.setAlignment(HorizontalAlignment.RIGHT);
        return s;
    }
}
