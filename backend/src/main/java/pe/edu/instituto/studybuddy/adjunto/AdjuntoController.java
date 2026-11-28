package pe.edu.instituto.studybuddy.adjunto;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.instituto.studybuddy.adjunto.AdjuntoService.AdjuntoDto;
import pe.edu.instituto.studybuddy.common.ApiException;
import pe.edu.instituto.studybuddy.usuario.UsuarioActual;

@RestController
@RequestMapping("/api/adjuntos")
public class AdjuntoController {

    private static final Pattern CLAVE = Pattern.compile("^adjuntos/\\d{4}/\\d{2}/[0-9a-f-]{36}\\.(png|jpg|webp)$");

    private final AdjuntoService servicio;
    private final AlmacenamientoService almacenamiento;
    private final UsuarioActual actual;

    public AdjuntoController(AdjuntoService servicio, AlmacenamientoService almacenamiento, UsuarioActual actual) {
        this.servicio = servicio;
        this.almacenamiento = almacenamiento;
        this.actual = actual;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AdjuntoDto subir(@RequestParam("archivo") MultipartFile archivo) {
        return servicio.subir(archivo, actual.id());
    }

    @GetMapping("/{id}/url")
    public Map<String, String> url(@PathVariable Long id) {
        return Map.of("url", servicio.url(id));
    }

    /** Solo existe en desarrollo local: en AWS las imágenes salen de S3 con URL prefirmada. */
    @GetMapping("/local")
    public ResponseEntity<byte[]> local(@RequestParam String clave) throws IOException {
        if (!(almacenamiento instanceof LocalAlmacenamiento local) || !CLAVE.matcher(clave).matches()) {
            throw ApiException.noEncontrado("El archivo");
        }
        MediaType tipo = clave.endsWith(".png") ? MediaType.IMAGE_PNG
                : clave.endsWith(".jpg") ? MediaType.IMAGE_JPEG : MediaType.parseMediaType("image/webp");
        try {
            return ResponseEntity.ok().contentType(tipo).cacheControl(CacheControl.noCache()).body(local.leer(clave));
        } catch (java.nio.file.NoSuchFileException e) {
            throw ApiException.noEncontrado("El archivo");
        }
    }
}
