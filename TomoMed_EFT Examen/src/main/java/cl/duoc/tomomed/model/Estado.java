package cl.duoc.tomomed.model;
public enum Estado {
    RECEPCIONADA("Recepcionada"), EN_ANALISIS("En análisis"), VALIDADA("Validada"), ENTREGADA("Entregada");
    private final String etiqueta;
    Estado(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
