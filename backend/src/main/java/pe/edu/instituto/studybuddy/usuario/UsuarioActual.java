package pe.edu.instituto.studybuddy.usuario;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import pe.edu.instituto.studybuddy.common.ApiException;

/** Lee el usuario conectado desde el JWT de la petición. */
@Component
public class UsuarioActual {

    private final UsuarioRepository usuarios;

    public UsuarioActual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Optional<Long> idOpcional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return Optional.of(Long.valueOf(jwt.getSubject()));
        }
        return Optional.empty();
    }

    public Long id() {
        return idOpcional().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Inicia sesión"));
    }

    public Usuario usuario() {
        return usuarios.findById(id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "La cuenta ya no existe"));
    }
}
