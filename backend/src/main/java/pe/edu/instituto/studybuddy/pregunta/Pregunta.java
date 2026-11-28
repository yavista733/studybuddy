package pe.edu.instituto.studybuddy.pregunta;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import pe.edu.instituto.studybuddy.etiqueta.Etiqueta;
import pe.edu.instituto.studybuddy.usuario.Usuario;

@Entity
@Table(name = "pregunta")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(nullable = false)
    private boolean resuelta;

    @ManyToMany
    @JoinTable(name = "pregunta_etiqueta",
            joinColumns = @JoinColumn(name = "pregunta_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
    @OrderBy("nombre")
    private Set<Etiqueta> etiquetas = new LinkedHashSet<>();

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    protected Pregunta() {
    }

    public Pregunta(Usuario autor, String titulo, String contenido, Set<Etiqueta> etiquetas) {
        this.autor = autor;
        this.titulo = titulo;
        this.contenido = contenido;
        this.etiquetas = new LinkedHashSet<>(etiquetas);
    }

    @PrePersist
    void alCrear() {
        creadoEn = LocalDateTime.now();
        actualizadoEn = creadoEn;
    }

    @PreUpdate
    void alActualizar() {
        actualizadoEn = LocalDateTime.now();
    }

    public void editar(String titulo, String contenido, Set<Etiqueta> etiquetas) {
        this.titulo = titulo;
        this.contenido = contenido;
        this.etiquetas.clear();
        this.etiquetas.addAll(etiquetas);
    }

    public void marcarResuelta() {
        this.resuelta = true;
    }

    public Long getId() { return id; }
    public Usuario getAutor() { return autor; }
    public String getTitulo() { return titulo; }
    public String getContenido() { return contenido; }
    public boolean isResuelta() { return resuelta; }
    public Set<Etiqueta> getEtiquetas() { return etiquetas; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
}
