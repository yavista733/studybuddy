package pe.edu.instituto.studybuddy.etiqueta;

public record EtiquetaDto(Long id, String nombre) {

    public static EtiquetaDto de(Etiqueta e) {
        return new EtiquetaDto(e.getId(), e.getNombre());
    }
}
