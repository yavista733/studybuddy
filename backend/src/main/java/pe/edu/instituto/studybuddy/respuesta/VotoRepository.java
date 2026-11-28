package pe.edu.instituto.studybuddy.respuesta;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VotoRepository extends JpaRepository<Voto, Voto.Id> {

    long countByIdRespuestaId(Long respuestaId);

    @Query("select v.id.respuestaId, count(v) from Voto v where v.id.respuestaId in :ids group by v.id.respuestaId")
    List<Object[]> contarPorRespuesta(@Param("ids") Collection<Long> ids);

    @Query("select v.id.respuestaId from Voto v where v.id.usuarioId = :usuarioId and v.id.respuestaId in :ids")
    List<Long> votadasPor(@Param("usuarioId") Long usuarioId, @Param("ids") Collection<Long> ids);
}
