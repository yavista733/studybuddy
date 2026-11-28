package pe.edu.instituto.studybuddy.pregunta;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    /** Feed paginado. q llega ya en minúsculas y con comodines, o null. */
    @EntityGraph(attributePaths = "autor")
    @Query(value = """
            select p from Pregunta p
            where (:etiqueta is null or exists (
                     select 1 from Pregunta p2 join p2.etiquetas e
                     where p2 = p and e.nombre = :etiqueta))
              and (:q is null or lower(p.titulo) like :q or lower(p.contenido) like :q)
            """,
            countQuery = """
            select count(p) from Pregunta p
            where (:etiqueta is null or exists (
                     select 1 from Pregunta p2 join p2.etiquetas e
                     where p2 = p and e.nombre = :etiqueta))
              and (:q is null or lower(p.titulo) like :q or lower(p.contenido) like :q)
            """)
    Page<Pregunta> buscar(@Param("etiqueta") String etiqueta, @Param("q") String q, Pageable pagina);
}
