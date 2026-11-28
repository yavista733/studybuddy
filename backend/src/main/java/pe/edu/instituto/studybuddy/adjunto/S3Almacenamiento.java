package pe.edu.instituto.studybuddy.adjunto;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * S3Client.create() toma las credenciales del rol IAM de la instancia
 * y la región de AWS_REGION. No hay claves en el código.
 */
@Service
@ConditionalOnProperty(name = "app.almacenamiento", havingValue = "s3")
public class S3Almacenamiento implements AlmacenamientoService {

    private final S3Client s3 = S3Client.create();
    private final S3Presigner presigner = S3Presigner.create();
    private final String bucket;

    public S3Almacenamiento(@Value("${app.s3-bucket}") String bucket) {
        if (bucket == null || bucket.isBlank()) {
            throw new IllegalStateException("Falta S3_BUCKET con almacenamiento s3");
        }
        this.bucket = bucket;
    }

    @Override
    public void guardar(String clave, byte[] contenido, String tipoMime) {
        s3.putObject(PutObjectRequest.builder().bucket(bucket).key(clave).contentType(tipoMime).build(),
                RequestBody.fromBytes(contenido));
    }

    @Override
    public String urlTemporal(String clave) {
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(clave).build();
        return presigner.presignGetObject(r -> r.signatureDuration(Duration.ofMinutes(15)).getObjectRequest(get))
                .url().toString();
    }

    @Override
    public void borrar(String clave) {
        s3.deleteObject(b -> b.bucket(bucket).key(clave));
    }
}
