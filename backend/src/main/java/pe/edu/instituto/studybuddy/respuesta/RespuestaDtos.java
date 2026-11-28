package pe.edu.instituto.studybuddy.respuesta;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pe.edu.instituto.studybuddy.adjunto.AdjuntoService.AdjuntoDto;
import pe.edu.instituto.studybuddy.usuario.AutorDto;

public final class RespuestaDtos {

    private RespuestaDtos() {
    }

    public record RespuestaRequest(
            @NotBlank @Size(max = 20000) String explicacion,
            @Size(max = 20000) String codigo,
            @Size(max = 30) String lenguaje,
            @Size(max = 5) List<Long> adjuntoIds) {
    }

    public record RespuestaDto(Long id, Long preguntaId, AutorDto autor, String explicacion, String codigo,
            String lenguaje, boolean validada, AutorDto validadaPor, LocalDateTime validadaEn, long votos,
            boolean votadaPorMi, List<AdjuntoDto> adjuntos, LocalDateTime creadoEn) {
    }

    /** Lo que devuelve votar, quitar voto o validar: el estado nuevo de la respuesta. */
    public record EstadoRespuesta(Long id, long votos, boolean votadaPorMi, boolean validada,
            boolean preguntaResuelta) {
    }
}
