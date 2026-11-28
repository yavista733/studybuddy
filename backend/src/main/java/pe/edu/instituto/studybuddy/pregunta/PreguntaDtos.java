package pe.edu.instituto.studybuddy.pregunta;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.instituto.studybuddy.adjunto.AdjuntoService.AdjuntoDto;
import pe.edu.instituto.studybuddy.etiqueta.EtiquetaDto;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.RespuestaDto;
import pe.edu.instituto.studybuddy.usuario.AutorDto;

public final class PreguntaDtos {

    private PreguntaDtos() {
    }

    public record PreguntaRequest(
            @NotBlank @Size(min = 10, max = 200, message = "debe tener entre 10 y 200 caracteres") String titulo,
            @NotBlank @Size(max = 20000) String contenido,
            @NotNull @Size(min = 1, max = 5, message = "elige de 1 a 5 etiquetas") List<Long> etiquetaIds,
            @Size(max = 5) List<Long> adjuntoIds) {
    }

    public record PreguntaResumen(Long id, String titulo, String extracto, AutorDto autor,
            List<EtiquetaDto> etiquetas, boolean resuelta, long respuestas, LocalDateTime creadoEn) {
    }

    public record PreguntaDetalle(Long id, String titulo, String contenido, AutorDto autor,
            List<EtiquetaDto> etiquetas, boolean resuelta, LocalDateTime creadoEn, LocalDateTime actualizadoEn,
            List<AdjuntoDto> adjuntos, List<RespuestaDto> respuestas) {
    }

    public record Pagina<T>(List<T> contenido, int pagina, int tamano, long total, int totalPaginas) {
    }
}
