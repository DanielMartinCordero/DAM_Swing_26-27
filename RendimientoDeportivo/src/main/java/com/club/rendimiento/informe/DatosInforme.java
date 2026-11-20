package com.club.rendimiento.informe;

import com.club.rendimiento.calculo.AnalisisDeportista;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Agrupa todo lo que necesita el PDF, ya calculado. GeneradorPDF solo dibuja: no calcula nada.
 */
public class DatosInforme {

    private final String nombreClub;
    private final AnalisisDeportista analisis;
    private final LocalDate fechaGeneracion;
    private final String rutaLogo;
    private final String rutaFoto;            // null si el deportista no tiene foto válida
    private final String rutaImagenGenerica;
    private final String textoResumen;
    private final String resumenEjecutivo;
    private final List<String> interpretacion;
    private final List<String> limitaciones;
    private final File graficoCarga;
    private final File graficoMarcas;         // null si no hay pruebas

    public DatosInforme(String nombreClub, AnalisisDeportista analisis, LocalDate fechaGeneracion,
                        String rutaLogo, String rutaFoto, String rutaImagenGenerica,
                        String textoResumen, String resumenEjecutivo, List<String> interpretacion,
                        List<String> limitaciones, File graficoCarga, File graficoMarcas) {
        this.nombreClub = nombreClub;
        this.analisis = analisis;
        this.fechaGeneracion = fechaGeneracion;
        this.rutaLogo = rutaLogo;
        this.rutaFoto = rutaFoto;
        this.rutaImagenGenerica = rutaImagenGenerica;
        this.textoResumen = textoResumen;
        this.resumenEjecutivo = resumenEjecutivo;
        this.interpretacion = interpretacion;
        this.limitaciones = limitaciones;
        this.graficoCarga = graficoCarga;
        this.graficoMarcas = graficoMarcas;
    }

    public String getNombreClub() { return nombreClub; }
    public AnalisisDeportista getAnalisis() { return analisis; }
    public LocalDate getFechaGeneracion() { return fechaGeneracion; }
    public String getRutaLogo() { return rutaLogo; }
    public String getRutaFoto() { return rutaFoto; }
    public String getRutaImagenGenerica() { return rutaImagenGenerica; }
    public String getTextoResumen() { return textoResumen; }
    public String getResumenEjecutivo() { return resumenEjecutivo; }
    public List<String> getInterpretacion() { return interpretacion; }
    public List<String> getLimitaciones() { return limitaciones; }
    public File getGraficoCarga() { return graficoCarga; }
    public File getGraficoMarcas() { return graficoMarcas; }
}
