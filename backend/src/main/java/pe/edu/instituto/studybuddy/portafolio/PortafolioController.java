package pe.edu.instituto.studybuddy.portafolio;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.instituto.studybuddy.portafolio.PortafolioService.Portafolio;

@RestController
@RequestMapping("/api/portafolio")
public class PortafolioController {

    private final PortafolioService servicio;

    public PortafolioController(PortafolioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{slug}")
    public Portafolio portafolio(@PathVariable String slug) {
        return servicio.de(slug);
    }
}
