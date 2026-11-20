package com.club.rendimiento.informe;

import com.club.rendimiento.util.Rutas;
import com.club.rendimiento.calculo.AnalisisDeportista;
import com.club.rendimiento.calculo.CalculadoraIndicadores;
import com.club.rendimiento.calculo.Interpretacion;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Validador;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Coordina la generación del informe: comprueba los datos, obtiene el análisis (reutilizando
 * CalculadoraIndicadores), genera los gráficos PNG y llama a GeneradorPDF.
 */
public class ServicioInforme {

    public static final String RUTA_LOGO = "imagenes/logo_club.png";
    public static final String RUTA_IMAGEN_GENERICA = "imagenes/atleta_generica.png";

    private final Club club;

    public ServicioInforme(Club club) {
        this.club = club;
    }

    /**
     * Verifica que hay información suficiente. Lanza excepción si el informe no puede generarse
     * y devuelve una lista de avisos (no bloqueantes) en caso contrario.
     */
    public List<String> comprobar(String idDeportista, LocalDate desde, LocalDate hasta) throws DatosInvalidosException {
        Validador.validarPeriodo(desde, hasta);
        Deportista d = club.buscarDeportista(idDeportista)
                .orElseThrow(() -> new DatosInvalidosException("Selecciona un deportista existente."));
        int sesiones = club.entrenamientosDe(d.getId(), desde, hasta).size();
        int pruebas = club.pruebasDe(d.getId(), desde, hasta).size();
        List<String> errores = new ArrayList<>();
        if (sesiones == 0) errores.add("No hay sesiones de entrenamiento de " + d.getNombre() + " en el periodo.");
        if (pruebas == 0) errores.add("No hay tests de 5 km de " + d.getNombre() + " en el periodo.");
        if (!errores.isEmpty()) throw new DatosInvalidosException(errores);

        List<String> avisos = new ArrayList<>();
        AnalisisDeportista a = CalculadoraIndicadores.analizar(club, d, desde, hasta);
        if (!a.hayMediaMovil()) avisos.add("No hay tres semanas completas: la media móvil aparecerá como «datos insuficientes».");
        if (a.getRegresion() == null) avisos.add("Hay menos de dos tests en fechas distintas: no se mostrará la recta de regresión.");
        else if (a.getRegresion().esPocoFiable()) avisos.add("Solo hay dos tests: la tendencia será poco fiable.");
        if (rutaFotoValida(d) == null) avisos.add("El deportista no tiene fotografía válida: se usará una imagen genérica.");
        if (!Rutas.archivo(RUTA_LOGO).isFile()) avisos.add("No se encuentra el logotipo (" + RUTA_LOGO + "): el informe saldrá sin él.");
        return avisos;
    }

    /** Genera el PDF en 'destino'. Si algo falla no deja un archivo a medias. */
    public File generar(String idDeportista, LocalDate desde, LocalDate hasta, File destino)
            throws DatosInvalidosException, IOException {
        comprobar(idDeportista, desde, hasta);
        File archivo = conExtensionPdf(destino);
        comprobarDestino(archivo);

        Deportista d = club.buscarDeportista(idDeportista).orElseThrow();
        AnalisisDeportista a = CalculadoraIndicadores.analizar(club, d, desde, hasta);

        File carpetaTemporal = Files.createTempDirectory("informe_graficos").toFile();
        File graficoCarga = new File(carpetaTemporal, "grafico_carga.png");
        File graficoMarcas = new File(carpetaTemporal, "grafico_marcas.png");
        try {
            GeneradorGraficos graficos = new GeneradorGraficos();
            graficos.graficoCargaSemanal(a.getSemanas(), graficoCarga);
            graficos.graficoMarcas(a.getPruebas(), a.getRegresion(), graficoMarcas);

            DatosInforme datos = new DatosInforme(club.getNombre(), a, LocalDate.now(),
                    Rutas.ruta(RUTA_LOGO), rutaFotoValida(d), Rutas.ruta(RUTA_IMAGEN_GENERICA),
                    Interpretacion.resumen(a), Interpretacion.resumenEjecutivo(a),
                    Interpretacion.interpretacion(a), Interpretacion.limitaciones(),
                    graficoCarga, graficoMarcas);
            new GeneradorPDF().generar(datos, archivo);
            return archivo;
        } catch (IOException | RuntimeException e) {
            archivo.delete();   // no dejar un PDF corrupto
            throw e;
        } finally {
            graficoCarga.delete();
            graficoMarcas.delete();
            carpetaTemporal.delete();
        }
    }

    /** Devuelve la ruta de la foto si existe y es una imagen legible; si no, null. */
    public static String rutaFotoValida(Deportista d) {
        if (d.getRutaFoto() == null) return null;
        File f = Rutas.archivo(d.getRutaFoto());
        if (!f.isFile()) return null;
        try {
            return ImageIO.read(f) != null ? f.getPath() : null;
        } catch (IOException e) {
            return null;
        }
    }

    public static File conExtensionPdf(File f) {
        return f.getName().toLowerCase().endsWith(".pdf") ? f : new File(f.getParentFile(), f.getName() + ".pdf");
    }

    private static void comprobarDestino(File archivo) throws IOException {
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta == null || !carpeta.isDirectory()) {
            throw new IOException("La carpeta de destino no existe: " + carpeta);
        }
        if (!carpeta.canWrite()) {
            throw new IOException("No hay permiso de escritura en " + carpeta);
        }
        if (archivo.exists() && !archivo.canWrite()) {
            throw new IOException("El archivo " + archivo.getName() + " está protegido o abierto en otro programa.");
        }
    }
}
