package pe.edu.instituto.studybuddy.adjunto;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "adjunto")
public class Adjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "clave_s3", nullable = false, unique = true)
    private String claveS3;

    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal;

    @Column(name = "tipo_mime", nullable = false, length = 80)
    private String tipoMime;

    @Column(name = "tamano_bytes", nullable = false)
    private long tamanoBytes;

    @Column(name = "subido_por", nullable = false)
    private Long subidoPor;

    @Column(name = "pregunta_id")
    private Long preguntaId;

    @Column(name = "respuesta_id")
    private Long respuestaId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    protected Adjunto() {
    }

    public Adjunto(String claveS3, String nombreOriginal, String tipoMime, long tamanoBytes, Long subidoPor) {
        this.claveS3 = claveS3;
        this.nombreOriginal = nombreOriginal;
        this.tipoMime = tipoMime;
        this.tamanoBytes = tamanoBytes;
        this.subidoPor = subidoPor;
    }

    @PrePersist
    void alCrear() {
        creadoEn = LocalDateTime.now();
    }

    public boolean estaLibre() {
        return preguntaId == null && respuestaId == null;
    }

    public void vincularPregunta(Long preguntaId) { this.preguntaId = preguntaId; }
    public void vincularRespuesta(Long respuestaId) { this.respuestaId = respuestaId; }

    public Long getId() { return id; }
    public String getClaveS3() { return claveS3; }
    public String getNombreOriginal() { return nombreOriginal; }
    public String getTipoMime() { return tipoMime; }
    public long getTamanoBytes() { return tamanoBytes; }
    public Long getSubidoPor() { return subidoPor; }
    public Long getPreguntaId() { return preguntaId; }
    public Long getRespuestaId() { return respuestaId; }
}
