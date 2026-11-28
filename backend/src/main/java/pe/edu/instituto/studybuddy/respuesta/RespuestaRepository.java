package pe.edu.instituto.studybuddy.respuesta;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {

    @EntityGraph(attributePaths = {"autor", "validadaPor"})
    List<Respuesta> findByPreguntaIdOrderByCreadoEnAsc(Long preguntaId);

    boolean existsByPreguntaIdAndValidadaTrue(Long preguntaId);

    /** Devuelve pares [preguntaId, cantidad] para armar el feed sin N+1. */
    @Query("select r.pregunta.id, count(r) from Respuesta r where r.pregunta.id in :ids group by r.pregunta.id")
    List<Object[]> contarPorPregunta(@Param("ids") Collection<Long> ids);

    @EntityGraph(attributePaths = {"pregunta"})
    @Query("select r from Respuesta r where r.autor.id = :autorId and r.validada = true order by r.validadaEn desc")
    List<Respuesta> validadasDe(@Param("autorId") Long autorId);
}
