package pe.edu.instituto.studybuddy.adjunto;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.almacenamiento", havingValue = "local", matchIfMissing = true)
public class LocalAlmacenamiento implements AlmacenamientoService {

    private final Path raiz;

    public LocalAlmacenamiento(@Value("${app.carpeta-local:uploads}") String carpeta) {
        this.raiz = Path.of(carpeta).toAbsolutePath().normalize();
    }

    @Override
    public void guardar(String clave, byte[] contenido, String tipoMime) {
        try {
            Path destino = ruta(clave);
            Files.createDirectories(destino.getParent());
            Files.write(destino, contenido);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** URL relativa servida por AdjuntoController#local. */
    @Override
    public String urlTemporal(String clave) {
        return "/api/adjuntos/local?clave=" + URLEncoder.encode(clave, StandardCharsets.UTF_8);
    }

    @Override
    public void borrar(String clave) {
        try {
            Files.deleteIfExists(ruta(clave));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public byte[] leer(String clave) throws IOException {
        return Files.readAllBytes(ruta(clave));
    }

    private Path ruta(String clave) {
        Path p = raiz.resolve(clave).normalize();
        if (!p.startsWith(raiz)) {
            throw new IllegalArgumentException("Clave fuera de la carpeta de adjuntos");
        }
        return p;
    }
}
