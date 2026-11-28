package pe.edu.instituto.studybuddy.adjunto;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.instituto.studybuddy.common.ApiException;

@Service
public class AdjuntoService {

    public static final long MAXIMO_BYTES = 5L * 1024 * 1024;
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/png", "png", "image/jpeg", "jpg", "image/webp", "webp");

    private final AdjuntoRepository adjuntos;
    private final AlmacenamientoService almacenamiento;

    public AdjuntoService(AdjuntoRepository adjuntos, AlmacenamientoService almacenamiento) {
        this.adjuntos = adjuntos;
        this.almacenamiento = almacenamiento;
    }

    public record AdjuntoDto(Long id, String nombre, String tipoMime, long tamanoBytes) {
        static AdjuntoDto de(Adjunto a) {
            return new AdjuntoDto(a.getId(), a.getNombreOriginal(), a.getTipoMime(), a.getTamanoBytes());
        }
    }

    @Transactional
    public AdjuntoDto subir(MultipartFile archivo, Long usuarioId) {
        if (archivo == null || archivo.isEmpty()) {
            throw ApiException.invalido("Adjunta un archivo");
        }
        if (archivo.getSize() > MAXIMO_BYTES) {
            throw ApiException.invalido("El archivo supera los 5 MB");
        }
        byte[] bytes;
        try {
            bytes = archivo.getBytes();
        } catch (IOException e) {
            throw ApiException.invalido("No se pudo leer el archivo");
        }
        // El tipo se decide por los primeros bytes, no por lo que declara el navegador.
        String tipo = detectarTipo(bytes);
        if (tipo == null) {
            throw ApiException.invalido("Solo se aceptan imágenes PNG, JPG o WEBP");
        }
        LocalDate hoy = LocalDate.now();
        String clave = "adjuntos/%d/%02d/%s.%s".formatted(hoy.getYear(), hoy.getMonthValue(), UUID.randomUUID(),
                EXTENSIONES.get(tipo));
        almacenamiento.guardar(clave, bytes, tipo);
        String nombre = archivo.getOriginalFilename() == null ? "imagen" : archivo.getOriginalFilename();
        if (nombre.length() > 255) {
            nombre = nombre.substring(nombre.length() - 255);
        }
        return AdjuntoDto.de(adjuntos.save(new Adjunto(clave, nombre, tipo, bytes.length, usuarioId)));
    }

    @Transactional(readOnly = true)
    public String url(Long id) {
        Adjunto a = adjuntos.findById(id).orElseThrow(() -> ApiException.noEncontrado("El adjunto"));
        return almacenamiento.urlTemporal(a.getClaveS3());
    }

    /** Vincula adjuntos recién subidos a una pregunta. Solo los del propio usuario y aún sin dueño. */
    @Transactional
    public void vincularAPregunta(Collection<Long> ids, Long usuarioId, Long preguntaId) {
        for (Adjunto a : propiosLibres(ids, usuarioId)) {
            a.vincularPregunta(preguntaId);
        }
    }

    @Transactional
    public void vincularARespuesta(Collection<Long> ids, Long usuarioId, Long respuestaId) {
        for (Adjunto a : propiosLibres(ids, usuarioId)) {
            a.vincularRespuesta(respuestaId);
        }
    }

    private List<Adjunto> propiosLibres(Collection<Long> ids, Long usuarioId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Adjunto> encontrados = adjuntos.findAllById(ids);
        if (encontrados.size() != ids.size()
                || encontrados.stream().anyMatch(a -> !a.getSubidoPor().equals(usuarioId) || !a.estaLibre())) {
            throw ApiException.invalido("Algún adjunto no existe, no es tuyo o ya está en uso");
        }
        return encontrados;
    }

    static String detectarTipo(byte[] b) {
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "image/png";
        }
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}
