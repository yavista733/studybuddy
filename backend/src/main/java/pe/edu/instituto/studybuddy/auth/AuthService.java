package pe.edu.instituto.studybuddy.auth;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.instituto.studybuddy.auth.AuthDtos.LoginRequest;
import pe.edu.instituto.studybuddy.auth.AuthDtos.RegistroRequest;
import pe.edu.instituto.studybuddy.auth.AuthDtos.TokenResponse;
import pe.edu.instituto.studybuddy.common.ApiException;
import pe.edu.instituto.studybuddy.common.Textos;
import pe.edu.instituto.studybuddy.usuario.Rol;
import pe.edu.instituto.studybuddy.usuario.Usuario;
import pe.edu.instituto.studybuddy.usuario.UsuarioDto;
import pe.edu.instituto.studybuddy.usuario.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final String codigoDocente;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, TokenService tokens,
            @Value("${app.codigo-docente}") String codigoDocente) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.codigoDocente = codigoDocente;
    }

    @Transactional
    public TokenResponse registrar(RegistroRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmail(email)) {
            throw ApiException.conflicto("Ya existe una cuenta con ese correo");
        }
        // Sin este control cualquiera podría registrarse como docente y validar respuestas.
        if (req.rol() == Rol.DOCENTE && !codigoDocente.equals(req.codigoDocente())) {
            throw ApiException.prohibido("El código de docente no es correcto");
        }
        Usuario nuevo = new Usuario(req.nombre().trim(), email, passwordEncoder.encode(req.password()),
                req.rol(), blancoANulo(req.carrera()), slugLibre(req.nombre()));
        usuarios.save(nuevo);
        return new TokenResponse(tokens.emitir(nuevo), UsuarioDto.de(nuevo));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        Usuario usuario = usuarios.findByEmail(req.email().trim().toLowerCase(Locale.ROOT))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return new TokenResponse(tokens.emitir(usuario), UsuarioDto.de(usuario));
    }

    private String slugLibre(String nombre) {
        String base = Textos.slug(nombre);
        String slug = base;
        int n = 2;
        while (usuarios.existsBySlug(slug)) {
            slug = base + "-" + n++;
        }
        return slug;
    }

    private static String blancoANulo(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
