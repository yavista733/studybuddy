package pe.edu.instituto.studybuddy.adjunto;

/**
 * Dónde se guardan los archivos. En local es una carpeta del disco; en AWS es S3.
 * Spring elige la implementación con app.almacenamiento, sin tocar el resto del código.
 */
public interface AlmacenamientoService {

    void guardar(String clave, byte[] contenido, String tipoMime);

    String urlTemporal(String clave);

    void borrar(String clave);
}
