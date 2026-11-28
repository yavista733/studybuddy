package pe.edu.instituto.studybuddy.estado;

import java.time.Duration;
import java.time.Instant;

import javax.sql.DataSource;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Resumen público de dónde y cómo corre la aplicación. No expone contraseñas ni hosts completos. */
@RestController
@RequestMapping("/api/estado")
public class EstadoController {

    private final InfoInstancia info;
    private final DataSource dataSource;
    private final BuildProperties build;
    private final String almacenamiento;
    private final String dbUrl;

    public EstadoController(InfoInstancia info, DataSource dataSource, ObjectProvider<BuildProperties> build,
            @Value("${app.almacenamiento}") String almacenamiento,
            @Value("${spring.datasource.url}") String dbUrl) {
        this.info = info;
        this.dataSource = dataSource;
        this.build = build.getIfAvailable();
        this.almacenamiento = almacenamiento;
        this.dbUrl = dbUrl;
    }

    public record BaseDatos(boolean conectada, String tipo, String version, Long latenciaMs) {
    }

    public record Estado(String entorno, String instancia, String zona, String region, String version,
            Instant compilado, Instant inicio, long segundosActivo, String almacenamiento, BaseDatos baseDatos,
            Instant ahora) {
    }

    @GetMapping
    public Estado estado() {
        Instant ahora = Instant.now();
        return new Estado(info.enAws() ? "AWS" : "Local", info.instancia(), info.zona(), info.region(),
                build == null ? "dev" : build.getVersion(), build == null ? null : build.getTime(),
                info.inicio(), Duration.between(info.inicio(), ahora).toSeconds(),
                "s3".equals(almacenamiento) ? "Amazon S3" : "Carpeta local", baseDatos(), ahora);
    }

    private BaseDatos baseDatos() {
        String tipo = dbUrl.contains(".rds.amazonaws.com") ? "Amazon RDS MySQL" : "MySQL local";
        long t0 = System.nanoTime();
        try (var con = dataSource.getConnection(); var st = con.createStatement();
                var rs = st.executeQuery("SELECT VERSION()")) {
            rs.next();
            return new BaseDatos(true, tipo, rs.getString(1), (System.nanoTime() - t0) / 1_000_000);
        } catch (Exception e) {
            return new BaseDatos(false, tipo, null, null);
        }
    }
}
