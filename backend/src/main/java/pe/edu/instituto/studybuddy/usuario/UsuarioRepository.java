package pe.edu.instituto.studybuddy.usuario;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findBySlug(String slug);

    boolean existsByEmail(String email);

    boolean existsBySlug(String slug);
}
