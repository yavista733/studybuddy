package pe.edu.instituto.studybuddy.portafolio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.instituto.studybuddy.common.ApiException;
import pe.edu.instituto.studybuddy.common.Textos;
import pe.edu.instituto.studybuddy.etiqueta.Etiqueta;
import pe.edu.instituto.studybuddy.respuesta.Respuesta;
import pe.edu.instituto.studybuddy.respuesta.RespuestaRepository;
import pe.edu.instituto.studybuddy.usuario.Rol;
import pe.edu.instituto.studybuddy.usuario.Usuario;
import pe.edu.instituto.studybuddy.usuario.UsuarioRepository;

/** El portafolio no tiene tabla: sale de las respuestas validadas de cada usuario (RF-03). */
@Service
public class PortafolioService {

    private final UsuarioRepository usuarios;
    private final RespuestaRepository respuestas;

    public PortafolioService(UsuarioRepository usuarios, RespuestaRepository respuestas) {
        this.usuarios = usuarios;
        this.respuestas = respuestas;
    }

    public record Aporte(Long respuestaId, Long preguntaId, String preguntaTitulo, String extracto,
            LocalDateTime validadaEn) {
    }

    public record Grupo(String etiqueta, List<Aporte> aportes) {
    }

    public record Portafolio(String nombre, String slug, Rol rol, String carrera, String bio,
            int respuestasValidadas, List<Grupo> grupos) {
    }

    @Transactional(readOnly = true)
    public Portafolio de(String slug) {
        Usuario u = usuarios.findBySlug(slug).orElseThrow(() -> ApiException.noEncontrado("El portafolio"));
        List<Respuesta> validadas = respuestas.validadasDe(u.getId());
        Map<String, List<Aporte>> porEtiqueta = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Respuesta r : validadas) {
            Aporte a = new Aporte(r.getId(), r.getPregunta().getId(), r.getPregunta().getTitulo(),
                    Textos.extracto(r.getExplicacion(), 160), r.getValidadaEn());
            for (Etiqueta e : r.getPregunta().getEtiquetas()) {
                porEtiqueta.computeIfAbsent(e.getNombre(), k -> new ArrayList<>()).add(a);
            }
        }
        List<Grupo> grupos = porEtiqueta.entrySet().stream().map(en -> new Grupo(en.getKey(), en.getValue())).toList();
        return new Portafolio(u.getNombre(), u.getSlug(), u.getRol(), u.getCarrera(), u.getBio(), validadas.size(),
                grupos);
    }
}
