package com.club.rendimiento.calculo;

import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Entrenamiento;
import com.club.rendimiento.modelo.PruebaRendimiento;
import java.time.LocalDate;
import java.util.List;

/**
 * Todos los indicadores de un deportista en un periodo. Lo construye CalculadoraIndicadores
 * y lo consumen la interfaz, el Excel y el PDF: así los tres muestran exactamente los mismos resultados.
 */
public class AnalisisDeportista {

    Deportista deportista;
    LocalDate desde;
    LocalDate hasta;
    List<Entrenamiento> sesiones;
    List<PruebaRendimiento> pruebas;
    List<SemanaEntrenamiento> semanas;

    int numSesiones;
    double kmTotales;
    int minutosTotales;
    double cargaTotal;
    int semanasCompletas;

    Integer mejorMarca;        // segundos, null si no hay pruebas
    Integer primeraMarca;
    Integer ultimaMarca;
    Integer evolucionSeg;      // última - primera (negativo = mejora)

    ResumenEstadistico estCargaSemanal;     // sobre semanas completas
    ResumenEstadistico estDistanciaSesion;  // sobre sesiones con distancia > 0
    Double kmSemanalesMedios;
    Double cargaSemanalMedia;
    Double cambioCargaPct;     // 2.ª mitad de semanas completas vs 1.ª mitad

    ResultadoRegresion regresion;           // null si < 2 pruebas o todas el mismo día
    ResultadoCorrelacion correlacion;

    AnalisisDeportista() { }

    public Deportista getDeportista() { return deportista; }
    public LocalDate getDesde() { return desde; }
    public LocalDate getHasta() { return hasta; }
    public List<Entrenamiento> getSesiones() { return sesiones; }
    public List<PruebaRendimiento> getPruebas() { return pruebas; }
    public List<SemanaEntrenamiento> getSemanas() { return semanas; }
    public int getNumSesiones() { return numSesiones; }
    public double getKmTotales() { return kmTotales; }
    public int getMinutosTotales() { return minutosTotales; }
    public double getCargaTotal() { return cargaTotal; }
    public int getSemanasCompletas() { return semanasCompletas; }
    public Integer getMejorMarca() { return mejorMarca; }
    public Integer getPrimeraMarca() { return primeraMarca; }
    public Integer getUltimaMarca() { return ultimaMarca; }
    public Integer getEvolucionSeg() { return evolucionSeg; }
    public ResumenEstadistico getEstCargaSemanal() { return estCargaSemanal; }
    public ResumenEstadistico getEstDistanciaSesion() { return estDistanciaSesion; }
    public Double getKmSemanalesMedios() { return kmSemanalesMedios; }
    public Double getCargaSemanalMedia() { return cargaSemanalMedia; }
    public Double getCambioCargaPct() { return cambioCargaPct; }
    public ResultadoRegresion getRegresion() { return regresion; }
    public ResultadoCorrelacion getCorrelacion() { return correlacion; }

    public boolean hayMediaMovil() {
        return semanas.stream().anyMatch(s -> s.getMediaMovil() != null);
    }

    /** Diferencia (s) de una prueba respecto al primer test del periodo. */
    public int diferenciaConPrimerTest(PruebaRendimiento p) {
        return p.getMarcaSeg() - primeraMarca;
    }
}
