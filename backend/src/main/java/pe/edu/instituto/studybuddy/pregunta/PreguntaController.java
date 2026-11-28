package pe.edu.instituto.studybuddy.pregunta;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.Pagina;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.PreguntaDetalle;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.PreguntaRequest;
import pe.edu.instituto.studybuddy.pregunta.PreguntaDtos.PreguntaResumen;

@RestController
@RequestMapping("/api/preguntas")
public class PreguntaController {

    private final PreguntaService servicio;

    public PreguntaController(PreguntaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public Pagina<PreguntaResumen> feed(@RequestParam(required = false) String etiqueta,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return servicio.feed(etiqueta, q, page, size);
    }

    @GetMapping("/{id}")
    public PreguntaDetalle detalle(@PathVariable Long id) {
        return servicio.detalle(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreguntaDetalle crear(@Valid @RequestBody PreguntaRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    public PreguntaDetalle editar(@PathVariable Long id, @Valid @RequestBody PreguntaRequest req) {
        return servicio.editar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        servicio.borrar(id);
    }
}
