package pe.edu.instituto.studybuddy.respuesta;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.EstadoRespuesta;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.RespuestaDto;
import pe.edu.instituto.studybuddy.respuesta.RespuestaDtos.RespuestaRequest;

@RestController
public class RespuestaController {

    private final RespuestaService servicio;

    public RespuestaController(RespuestaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/api/preguntas/{preguntaId}/respuestas")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaDto crear(@PathVariable Long preguntaId, @Valid @RequestBody RespuestaRequest req) {
        return servicio.crear(preguntaId, req);
    }

    @PutMapping("/api/respuestas/{id}")
    public RespuestaDto editar(@PathVariable Long id, @Valid @RequestBody RespuestaRequest req) {
        return servicio.editar(id, req);
    }

    @DeleteMapping("/api/respuestas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        servicio.borrar(id);
    }

    @PostMapping("/api/respuestas/{id}/voto")
    public EstadoRespuesta votar(@PathVariable Long id) {
        return servicio.votar(id);
    }

    @DeleteMapping("/api/respuestas/{id}/voto")
    public EstadoRespuesta quitarVoto(@PathVariable Long id) {
        return servicio.quitarVoto(id);
    }

    @PostMapping("/api/respuestas/{id}/validar")
    public EstadoRespuesta validar(@PathVariable Long id) {
        return servicio.validar(id);
    }
}
