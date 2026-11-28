package pe.edu.instituto.studybuddy.usuario;

/** Datos públicos de un autor: nunca expone el correo. */
public record AutorDto(Long id, String nombre, String slug, Rol rol) {

    public static AutorDto de(Usuario u) {
        return u == null ? null : new AutorDto(u.getId(), u.getNombre(), u.getSlug(), u.getRol());
    }
}
