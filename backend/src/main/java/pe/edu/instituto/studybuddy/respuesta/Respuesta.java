package pe.edu.instituto.studybuddy.respuesta;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import pe.edu.instituto.studybuddy.pregunta.Pregunta;
import pe.edu.instituto.studybuddy.usuario.Usuario;

@Entity
@Table(name = "respuesta")
public class Respuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id", nullable = false)
    private Pregunta pregunta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explicacion;

    @Column(columnDefinition = "TEXT")
    private String codigo;

    @Column(length = 30)
    private String lenguaje;

    @Column(nullable = false)
    private boolean validada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validada_por")
    private Usuario validadaPor;

    @Column(name = "validada_en")
    private LocalDateTime validadaEn;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    protected Respuesta() {
    }

    public Respuesta(Pregunta pregunta, Usuario autor, String explicacion, String codigo, String lenguaje) {
        this.pregunta = pregunta;
        this.autor = autor;
        this.explicacion = explicacion;
        this.codigo = codigo;
        this.lenguaje = lenguaje;
    }

    @PrePersist
    void alCrear() {
        creadoEn = LocalDateTime.now();
    }

    public void editar(String explicacion, String codigo, String lenguaje) {
        this.explicacion = explicacion;
        this.codigo = codigo;
        this.lenguaje = lenguaje;
    }

    /**
     * Marca la respuesta como validada y la pregunta como resuelta.
     * validador es null cuando la validación llega por votos.
     */
    public void validar(Usuario validador) {
        if (validada) {
            return;
        }
        validada = true;
        validadaPor = validador;
        validadaEn = LocalDateTime.now();
        pregunta.marcarResuelta();
    }

    public Long getId() { return id; }
    public Pregunta getPregunta() { return pregunta; }
    public Usuario getAutor() { return autor; }
    public String getExplicacion() { return explicacion; }
    public String getCodigo() { return codigo; }
    public String getLenguaje() { return lenguaje; }
    public boolean isValidada() { return validada; }
    public Usuario getValidadaPor() { return validadaPor; }
    public LocalDateTime getValidadaEn() { return validadaEn; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
