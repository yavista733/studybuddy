package pe.edu.instituto.studybuddy.usuario;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioActual actual;

    public UsuarioController(UsuarioActual actual) {
        this.actual = actual;
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public UsuarioDto yo() {
        return UsuarioDto.de(actual.usuario());
    }
}
