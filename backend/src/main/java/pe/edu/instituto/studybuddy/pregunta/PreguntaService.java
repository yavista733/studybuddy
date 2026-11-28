package pe.edu.instituto.studybuddy.pregunta;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.instituto.studybuddy.adjunto.AdjuntoRepository;
import pe.edu.instituto.studybuddy.adjunto.AdjuntoService;
import pe.edu.instituto.studybuddy.adjunto.AdjuntoService.AdjuntoDto;
import pe.edu.instituto.studybuddy.common.ApiException;
import pe.edu.instituto.studybuddy.common.Textos;
import pe.edu.instituto.studybuddy.etiqueta.Etiqueta;
import pe.edu.instituto.studybuddy.etiqueta.EtiquetaDto;
import pe.edu.instituto.studybuddy.etiqueta.EtiquetaRepository;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.Pagina;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.PreguntaDetalle;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.PreguntaRequest;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.PreguntaResumen;
import pe.edu.instituto.studybuddy.respuesta.Respuesta;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.RespuestaDto;
import pe.edu.instituto.studybuddy.respuesta.RespuestaRepository;
import pe.edu.instituto.studybuddy.respuesta.VotoRepository;
import pe.edu.instituto.studybuddy.usuario.AutorDto;
import pe.edu.instituto.studybuddy.usuario.Usuario;
import pe.edu.instituto.studybuddy.usuario.UsuarioActual;

@Service
public class PreguntaService {

    private final PreguntaRepository preguntas;
    private final EtiquetaRepository etiquetas;
    private final RespuestaRepository respuestas;
    private final VotoRepository votos;
    private final AdjuntoRepository adjuntos;
    private final AdjuntoService adjuntoService;
    private final UsuarioActual actual;

    public PreguntaService(PreguntaRepository preguntas, EtiquetaRepository etiquetas, RespuestaRepository respuestas,
            VotoRepository votos, AdjuntoRepository adjuntos, AdjuntoService adjuntoService, UsuarioActual actual) {
        this.preguntas = preguntas;
        this.etiquetas = etiquetas;
        this.respuestas = respuestas;
        this.votos = votos;
        this.adjuntos = adjuntos;
        this.adjuntoService = adjuntoService;
        this.actual = actual;
    }

    @Transactional(readOnly = true)
    public Pagina<PreguntaResumen> feed(String etiqueta, String q, int pagina, int tamano) {
        String filtroEtiqueta = etiqueta == null || etiqueta.isBlank() ? null : etiqueta.trim();
        String filtroTexto = q == null || q.isBlank() ? null : "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
        PageRequest pr = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamano, 1), 50),
                Sort.by(Sort.Direction.DESC, "creadoEn").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<Pregunta> page = preguntas.buscar(filtroEtiqueta, filtroTexto, pr);

        Map<Long, Long> conteo = new HashMap<>();
        List<Long> ids = page.getContent().stream().map(Pregunta::getId).toList();
        if (!ids.isEmpty()) {
            respuestas.contarPorPregunta(ids).forEach(f -> conteo.put((Long) f[0], (Long) f[1]));
        }
        List<PreguntaResumen> contenido = page.getContent().stream()
                .map(p -> new PreguntaResumen(p.getId(), p.getTitulo(), Textos.extracto(p.getContenido(), 180),
                        AutorDto.de(p.getAutor()), etiquetasDe(p), p.isResuelta(), conteo.getOrDefault(p.getId(), 0L),
                        p.getCreadoEn()))
                .toList();
        return new Pagina<>(contenido, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PreguntaDetalle detalle(Long id) {
        Pregunta p = buscar(id);
        List<Respuesta> lista = respuestas.findByPreguntaIdOrderByCreadoEnAsc(id);
        List<Long> rids = lista.stream().map(Respuesta::getId).toList();

        Map<Long, Long> conteoVotos = new HashMap<>();
        Set<Long> mias = new HashSet<>();
        Map<Long, List<AdjuntoDto>> adjuntosPorRespuesta = new HashMap<>();
        if (!rids.isEmpty()) {
            votos.contarPorRespuesta(rids).forEach(f -> conteoVotos.put((Long) f[0], (Long) f[1]));
            actual.idOpcional().ifPresent(uid -> mias.addAll(votos.votadasPor(uid, rids)));
            adjuntos.findByRespuestaIdIn(rids).forEach(a -> adjuntosPorRespuesta
                    .computeIfAbsent(a.getRespuestaId(), k -> new java.util.ArrayList<>())
                    .add(new AdjuntoDto(a.getId(), a.getNombreOriginal(), a.getTipoMime(), a.getTamanoBytes())));
        }
        List<RespuestaDto> dtos = lista.stream()
                .map(r -> new RespuestaDto(r.getId(), id, AutorDto.de(r.getAutor()), r.getExplicacion(), r.getCodigo(),
                        r.getLenguaje(), r.isValidada(), AutorDto.de(r.getValidadaPor()), r.getValidadaEn(),
                        conteoVotos.getOrDefault(r.getId(), 0L), mias.contains(r.getId()),
                        adjuntosPorRespuesta.getOrDefault(r.getId(), List.of()), r.getCreadoEn()))
                // Primero las validadas, después por votos.
                .sorted(Comparator.comparing(RespuestaDto::validada).reversed()
                        .thenComparing(Comparator.comparingLong(RespuestaDto::votos).reversed()))
                .toList();
        List<AdjuntoDto> propios = adjuntos.findByPreguntaId(id).stream()
                .map(a -> new AdjuntoDto(a.getId(), a.getNombreOriginal(), a.getTipoMime(), a.getTamanoBytes()))
                .toList();
        return new PreguntaDetalle(p.getId(), p.getTitulo(), p.getContenido(), AutorDto.de(p.getAutor()),
                etiquetasDe(p), p.isResuelta(), p.getCreadoEn(), p.getActualizadoEn(), propios, dtos);
    }

    @Transactional
    public PreguntaDetalle crear(PreguntaRequest req) {
        Usuario autor = actual.usuario();
        Pregunta p = preguntas.save(new Pregunta(autor, req.titulo().trim(), req.contenido().trim(),
                resolverEtiquetas(req.etiquetaIds())));
        adjuntoService.vincularAPregunta(req.adjuntoIds(), autor.getId(), p.getId());
        return detalle(p.getId());
    }

    @Transactional
    public PreguntaDetalle editar(Long id, PreguntaRequest req) {
        Pregunta p = buscar(id);
        if (!p.getAutor().getId().equals(actual.id())) {
            throw ApiException.prohibido("Solo el autor puede editar la pregunta");
        }
        p.editar(req.titulo().trim(), req.contenido().trim(), resolverEtiquetas(req.etiquetaIds()));
        adjuntoService.vincularAPregunta(req.adjuntoIds(), p.getAutor().getId(), p.getId());
        preguntas.flush();
        return detalle(id);
    }

    @Transactional
    public void borrar(Long id) {
        Pregunta p = buscar(id);
        Usuario usuario = actual.usuario();
        if (!p.getAutor().getId().equals(usuario.getId()) && !usuario.esDocente()) {
            throw ApiException.prohibido("Solo el autor o un docente puede borrar la pregunta");
        }
        // Regla 2: una respuesta validada ya es parte del portafolio de otra persona.
        if (respuestas.existsByPreguntaIdAndValidadaTrue(id)) {
            throw ApiException.conflicto("La pregunta tiene una respuesta validada y no se puede borrar");
        }
        preguntas.delete(p);
    }

    private Pregunta buscar(Long id) {
        return preguntas.findById(id).orElseThrow(() -> ApiException.noEncontrado("La pregunta"));
    }

    private Set<Etiqueta> resolverEtiquetas(List<Long> ids) {
        Set<Long> unicos = new LinkedHashSet<>(ids);
        if (unicos.isEmpty() || unicos.size() > 5) {
            throw ApiException.invalido("Elige de 1 a 5 etiquetas");
        }
        List<Etiqueta> encontradas = etiquetas.findAllById(unicos);
        if (encontradas.size() != unicos.size()) {
            throw ApiException.invalido("Alguna etiqueta no existe");
        }
        return new LinkedHashSet<>(encontradas);
    }

    private static List<EtiquetaDto> etiquetasDe(Pregunta p) {
        return p.getEtiquetas().stream().map(EtiquetaDto::de).toList();
    }
}
