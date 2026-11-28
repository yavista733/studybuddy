package pe.edu.instituto.studybuddy.respuesta;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "voto")
public class Voto {

    @Embeddable
    public record Id(@Column(name = "usuario_id") Long usuarioId,
            @Column(name = "respuesta_id") Long respuestaId) implements Serializable {
    }

    @EmbeddedId
    private Id id;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    protected Voto() {
    }

    public Voto(Long usuarioId, Long respuestaId) {
        this.id = new Id(usuarioId, respuestaId);
    }

    @PrePersist
    void alCrear() {
        creadoEn = LocalDateTime.now();
    }

    public Id getId() { return id; }
}
