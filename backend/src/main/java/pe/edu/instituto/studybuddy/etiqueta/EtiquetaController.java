package pe.edu.instituto.studybuddy.etiqueta;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/etiquetas")
public class EtiquetaController {

    private final EtiquetaRepository etiquetas;

    public EtiquetaController(EtiquetaRepository etiquetas) {
        this.etiquetas = etiquetas;
    }

    @GetMapping
    public List<EtiquetaDto> listar() {
        return etiquetas.findAll(Sort.by("nombre")).stream().map(EtiquetaDto::de).toList();
    }
}
