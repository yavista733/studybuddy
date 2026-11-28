package pe.edu.instituto.studybuddy.respuesta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import pe.edu.instituto.studybuddy.adjunto.AdjuntoService;
import pe.edu.instituto.studybuddy.common.ApiException;
import pe.edu.instituto.studybuddy.pregunta.Pregunta;
import pe.edu.instituto.studybuddy.pregunta.PreguntaRepository;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.EstadoRespuesta;
import pe.edu.instituto.studybuddy.usuario.Rol;
import pe.edu.instituto.studybuddy.usuario.Usuario;
import pe.edu.instituto.studybuddy.usuario.UsuarioActual;

/** Los tres caminos de validación (regla 3) y el autor que intenta votarse (regla 4). */
class RespuestaServiceTest {

    private RespuestaRepository respuestas;
    private VotoRepository votos;
    private UsuarioActual actual;
    private RespuestaService servicio;

    private Usuario autorPregunta;
    private Usuario autorRespuesta;
    private Usuario otroAlumno;
    private Usuario docente;
    private Pregunta pregunta;
    private Respuesta respuesta;

    @BeforeEach
    void preparar() {
        respuestas = mock(RespuestaRepository.class);
        votos = mock(VotoRepository.class);
        actual = mock(UsuarioActual.class);
        servicio = new RespuestaService(respuestas, mock(PreguntaRepository.class), votos,
                mock(AdjuntoService.class), actual);

        autorPregunta = usuario(1L, Rol.ALUMNO);
        autorRespuesta = usuario(2L, Rol.ALUMNO);
        otroAlumno = usuario(3L, Rol.ALUMNO);
        docente = usuario(4L, Rol.DOCENTE);
        pregunta = new Pregunta(autorPregunta, "¿Cómo funciona un JOIN?", "contenido", Set.of());
        respuesta = new Respuesta(pregunta, autorRespuesta, "explicación", null, null);
        ReflectionTestUtils.setField(respuesta, "id", 10L);
        when(respuestas.findById(10L)).thenReturn(Optional.of(respuesta));
    }

    @Test
    @DisplayName("Un docente valida la respuesta y la pregunta queda resuelta")
    void docenteValida() {
        conectado(docente);

        EstadoRespuesta estado = servicio.validar(10L);

        assertThat(estado.validada()).isTrue();
        assertThat(estado.preguntaResuelta()).isTrue();
        assertThat(respuesta.getValidadaPor()).isSameAs(docente);
    }

    @Test
    @DisplayName("El autor de la pregunta acepta la respuesta")
    void autorDeLaPreguntaValida() {
        conectado(autorPregunta);

        EstadoRespuesta estado = servicio.validar(10L);

        assertThat(estado.validada()).isTrue();
        assertThat(respuesta.getValidadaPor()).isSameAs(autorPregunta);
    }

    @Test
    @DisplayName("Un alumno ajeno a la pregunta no puede validar")
    void alumnoAjenoNoValida() {
        conectado(otroAlumno);

        assertThatThrownBy(() -> servicio.validar(10L))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(respuesta.isValidada()).isFalse();
    }

    @Test
    @DisplayName("El quinto voto valida la respuesta sin validador")
    void quintoVotoValida() {
        conectado(otroAlumno);
        when(votos.existsById(any())).thenReturn(false);
        when(votos.countByIdRespuestaId(10L)).thenReturn(5L);

        EstadoRespuesta estado = servicio.votar(10L);

        assertThat(estado.validada()).isTrue();
        assertThat(estado.votos()).isEqualTo(5);
        assertThat(respuesta.getValidadaPor()).isNull();
        assertThat(pregunta.isResuelta()).isTrue();
    }

    @Test
    @DisplayName("Con cuatro votos la respuesta todavía no se valida")
    void cuartoVotoNoValida() {
        conectado(otroAlumno);
        when(votos.existsById(any())).thenReturn(false);
        when(votos.countByIdRespuestaId(10L)).thenReturn(4L);

        EstadoRespuesta estado = servicio.votar(10L);

        assertThat(estado.validada()).isFalse();
        assertThat(pregunta.isResuelta()).isFalse();
    }

    @Test
    @DisplayName("El autor no puede votar su propia respuesta")
    void autorNoSeVota() {
        conectado(autorRespuesta);

        assertThatThrownBy(() -> servicio.votar(10L))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado()).isEqualTo(HttpStatus.FORBIDDEN);
        verify(votos, never()).save(any());
    }

    @Test
    @DisplayName("Nadie vota dos veces la misma respuesta")
    void votoDuplicado() {
        conectado(otroAlumno);
        when(votos.existsById(any())).thenReturn(true);

        assertThatThrownBy(() -> servicio.votar(10L))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado()).isEqualTo(HttpStatus.CONFLICT);
        verify(votos, never()).save(any());
    }

    @Test
    @DisplayName("Validar dos veces conserva al primer validador")
    void validarEsIdempotente() {
        conectado(docente);
        servicio.validar(10L);
        conectado(autorPregunta);

        servicio.validar(10L);

        assertThat(respuesta.getValidadaPor()).isSameAs(docente);
    }

    private void conectado(Usuario u) {
        when(actual.usuario()).thenReturn(u);
        when(actual.id()).thenReturn(u.getId());
    }

    private static Usuario usuario(Long id, Rol rol) {
        Usuario u = new Usuario("Usuario " + id, "u" + id + "@demo.pe", "hash", rol, null, "u" + id);
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }
}
