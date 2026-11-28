package pe.edu.instituto.studybuddy.respuesta;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.instituto.studybuddy.adjunto.AdjuntoService;
import pe.edu.instituto.studybuddy.common.ApiException;
import pe.edu.instituto.studybuddy.pregunta.Pregunta;
import pe.edu.instituto.studybuddy.pregunta.PreguntaRepository;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.EstadoRespuesta;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.RespuestaDto;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.RespuestaRequest;
import pe.edu.instituto.studybuddy.usuario.AutorDto;
import pe.edu.instituto.studybuddy.usuario.Usuario;
import pe.edu.instituto.studybuddy.usuario.UsuarioActual;

/**
 * Regla 3 del negocio: una respuesta queda validada cuando la marca un docente,
 * cuando la acepta el autor de la pregunta o cuando llega a VOTOS_PARA_VALIDAR votos.
 */
@Service
public class RespuestaService {

    public static final int VOTOS_PARA_VALIDAR = 5;

    private final RespuestaRepository respuestas;
    private final PreguntaRepository preguntas;
    private final VotoRepository votos;
    private final AdjuntoService adjuntos;
    private final UsuarioActual actual;

    public RespuestaService(RespuestaRepository respuestas, PreguntaRepository preguntas, VotoRepository votos,
            AdjuntoService adjuntos, UsuarioActual actual) {
        this.respuestas = respuestas;
        this.preguntas = preguntas;
        this.votos = votos;
        this.adjuntos = adjuntos;
        this.actual = actual;
    }

    @Transactional
    public RespuestaDto crear(Long preguntaId, RespuestaRequest req) {
        Pregunta pregunta = preguntas.findById(preguntaId).orElseThrow(() -> ApiException.noEncontrado("La pregunta"));
        Usuario autor = actual.usuario();
        Respuesta r = respuestas.save(new Respuesta(pregunta, autor, req.explicacion().trim(),
                vacioANulo(req.codigo()), vacioANulo(req.lenguaje())));
        adjuntos.vincularARespuesta(req.adjuntoIds(), autor.getId(), r.getId());
        return aDto(r, 0, false);
    }

    @Transactional
    public RespuestaDto editar(Long id, RespuestaRequest req) {
        Respuesta r = buscar(id);
        Long uid = actual.id();
        if (!r.getAutor().getId().equals(uid)) {
            throw ApiException.prohibido("Solo el autor puede editar la respuesta");
        }
        r.editar(req.explicacion().trim(), vacioANulo(req.codigo()), vacioANulo(req.lenguaje()));
        adjuntos.vincularARespuesta(req.adjuntoIds(), uid, id);
        return aDto(r, votos.countByIdRespuestaId(id), votos.existsById(new Voto.Id(uid, id)));
    }

    @Transactional
    public void borrar(Long id) {
        Respuesta r = buscar(id);
        Usuario usuario = actual.usuario();
        if (!r.getAutor().getId().equals(usuario.getId()) && !usuario.esDocente()) {
            throw ApiException.prohibido("Solo el autor o un docente puede borrar la respuesta");
        }
        respuestas.delete(r);
    }

    @Transactional
    public EstadoRespuesta votar(Long id) {
        Respuesta r = buscar(id);
        Long uid = actual.id();
        // Regla 4: nadie vota su propia respuesta.
        if (r.getAutor().getId().equals(uid)) {
            throw ApiException.prohibido("No puedes votar tu propia respuesta");
        }
        Voto.Id vid = new Voto.Id(uid, id);
        if (votos.existsById(vid)) {
            throw ApiException.conflicto("Ya votaste esta respuesta");
        }
        votos.save(new Voto(uid, id));
        long total = votos.countByIdRespuestaId(id);
        if (total >= VOTOS_PARA_VALIDAR) {
            r.validar(null);
        }
        return estado(r, total, true);
    }

    /** Retirar el voto no quita una validación ya obtenida: el portafolio no cambia hacia atrás. */
    @Transactional
    public EstadoRespuesta quitarVoto(Long id) {
        Respuesta r = buscar(id);
        Long uid = actual.id();
        votos.deleteById(new Voto.Id(uid, id));
        votos.flush();
        return estado(r, votos.countByIdRespuestaId(id), false);
    }

    @Transactional
    public EstadoRespuesta validar(Long id) {
        Respuesta r = buscar(id);
        Usuario usuario = actual.usuario();
        boolean esAutorPregunta = r.getPregunta().getAutor().getId().equals(usuario.getId());
        if (!usuario.esDocente() && !esAutorPregunta) {
            throw ApiException.prohibido("Solo un docente o el autor de la pregunta puede validar");
        }
        r.validar(usuario);
        return estado(r, votos.countByIdRespuestaId(id), votos.existsById(new Voto.Id(usuario.getId(), id)));
    }

    private Respuesta buscar(Long id) {
        return respuestas.findById(id).orElseThrow(() -> ApiException.noEncontrado("La respuesta"));
    }

    private static EstadoRespuesta estado(Respuesta r, long total, boolean votadaPorMi) {
        return new EstadoRespuesta(r.getId(), total, votadaPorMi, r.isValidada(), r.getPregunta().isResuelta());
    }

    private static RespuestaDto aDto(Respuesta r, long total, boolean mia) {
        return new RespuestaDto(r.getId(), r.getPregunta().getId(), AutorDto.de(r.getAutor()), r.getExplicacion(),
                r.getCodigo(), r.getLenguaje(), r.isValidada(), AutorDto.de(r.getValidadaPor()), r.getValidadaEn(),
                total, mia, List.of(), r.getCreadoEn());
    }

    private static String vacioANulo(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
