package pe.edu.instituto.studybuddy.estado;

import java.net.InetAddress;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Identifica qué servidor atiende la petición. En EC2 el script de arranque
 * lee el ID de la instancia y la zona del servicio de metadatos y los deja
 * en INSTANCIA_ID y ZONA. En local se usa el nombre del equipo.
 */
@Component
public class InfoInstancia {

    private final String instancia;
    private final String zona;
    private final String region;
    private final boolean enAws;
    private final Instant inicio = Instant.now();

    public InfoInstancia(@Value("${INSTANCIA_ID:}") String instanciaId,
            @Value("${ZONA:}") String zona,
            @Value("${AWS_REGION:}") String region) {
        this.enAws = !instanciaId.isBlank();
        this.instancia = enAws ? instanciaId : "local-" + nombreEquipo();
        this.zona = zona.isBlank() ? null : zona;
        this.region = region.isBlank() ? null : region;
    }

    private static String nombreEquipo() {
        try {
            return InetAddress.getLocalHost().getHostName().toLowerCase();
        } catch (Exception e) {
            return "pc";
        }
    }

    public String instancia() { return instancia; }
    public String zona() { return zona; }
    public String region() { return region; }
    public boolean enAws() { return enAws; }
    public Instant inicio() { return inicio; }

    /** Valor de la cabecera X-Instancia, por ejemplo "i-0abc123 (us-east-1a)". */
    public String etiqueta() {
        return zona == null ? instancia : instancia + " (" + zona + ")";
    }
}
