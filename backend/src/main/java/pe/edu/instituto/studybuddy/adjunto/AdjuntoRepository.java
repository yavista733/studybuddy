package pe.edu.instituto.studybuddy.adjunto;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdjuntoRepository extends JpaRepository<Adjunto, Long> {

    List<Adjunto> findByPreguntaId(Long preguntaId);

    List<Adjunto> findByRespuestaIdIn(Collection<Long> respuestaIds);
}
