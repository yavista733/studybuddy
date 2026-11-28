package pe.edu.instituto.studybuddy.usuario;

public record UsuarioDto(Long id, String nombre, String email, Rol rol, String carrera, String slug, String bio) {

    public static UsuarioDto de(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getCarrera(), u.getSlug(), u.getBio());
    }
}
