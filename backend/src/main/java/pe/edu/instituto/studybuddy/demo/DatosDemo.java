package pe.edu.instituto.studybuddy.demo;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.instituto.studybuddy.etiqueta.Etiqueta;
import pe.edu.instituto.studybuddy.etiqueta.EtiquetaRepository;
import pe.edu.instituto.studybuddy.pregunta.Pregunta;
import pe.edu.instituto.studybuddy.pregunta.PreguntaRepository;
import pe.edu.instituto.studybuddy.respuesta.Respuesta;
import pe.edu.instituto.studybuddy.respuesta.RespuestaRepository;
import pe.edu.instituto.studybuddy.respuesta.Voto;
import pe.edu.instituto.studybuddy.respuesta.VotoRepository;
import pe.edu.instituto.studybuddy.usuario.Rol;
import pe.edu.instituto.studybuddy.usuario.Usuario;
import pe.edu.instituto.studybuddy.usuario.UsuarioRepository;

/**
 * Carga usuarios y preguntas ficticias para la demo cuando la base está vacía.
 * Se activa con DATOS_DEMO=true. No usa datos reales de alumnos (Ley 29733).
 * Todas las cuentas tienen la contraseña "demo12345".
 */
@Component
@ConditionalOnProperty(name = "app.datos-demo", havingValue = "true")
public class DatosDemo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDemo.class);

    private final UsuarioRepository usuarios;
    private final EtiquetaRepository etiquetas;
    private final PreguntaRepository preguntas;
    private final RespuestaRepository respuestas;
    private final VotoRepository votos;
    private final PasswordEncoder encoder;

    public DatosDemo(UsuarioRepository usuarios, EtiquetaRepository etiquetas, PreguntaRepository preguntas,
            RespuestaRepository respuestas, VotoRepository votos, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.etiquetas = etiquetas;
        this.preguntas = preguntas;
        this.respuestas = respuestas;
        this.votos = votos;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) {
            return;
        }
        String hash = encoder.encode("demo12345");
        Usuario docente = usuarios.save(new Usuario("Rosa Quispe", "docente@demo.pe", hash, Rol.DOCENTE,
                "Desarrollo de Software", "rosa-quispe"));
        Usuario ana = usuarios.save(new Usuario("Ana Torres", "ana@demo.pe", hash, Rol.ALUMNO,
                "Desarrollo de Software", "ana-torres"));
        Usuario luis = usuarios.save(new Usuario("Luis Mendoza", "luis@demo.pe", hash, Rol.ALUMNO,
                "Desarrollo de Software", "luis-mendoza"));
        Usuario carla = usuarios.save(new Usuario("Carla Rojas", "carla@demo.pe", hash, Rol.ALUMNO,
                "Redes y Comunicaciones", "carla-rojas"));
        Usuario diego = usuarios.save(new Usuario("Diego Paredes", "diego@demo.pe", hash, Rol.ALUMNO,
                "Desarrollo de Software", "diego-paredes"));

        Map<String, Etiqueta> e = new HashMap<>();
        etiquetas.findAll().forEach(x -> e.put(x.getNombre(), x));

        Pregunta p1 = pregunta(luis, "¿Por qué mi @Autowired da null en un método estático?",
                "Tengo un servicio de Spring y lo inyecto con @Autowired en un campo estático. Al llamarlo desde main sale NullPointerException.",
                e, "Java", "Spring Boot");
        Respuesta r1 = respuesta(p1, ana,
                "Spring inyecta dependencias en instancias que él crea, no en campos estáticos. Usa inyección por constructor y llama al servicio desde un bean, por ejemplo un CommandLineRunner.",
                "@Component\nclass Inicio implements CommandLineRunner {\n  private final MiServicio servicio;\n  Inicio(MiServicio servicio) { this.servicio = servicio; }\n  public void run(String... a) { servicio.procesar(); }\n}",
                "java");
        r1.validar(docente);

        Pregunta p2 = pregunta(carla, "useEffect se ejecuta dos veces en desarrollo",
                "En mi componente de React el fetch dentro de useEffect se dispara dos veces. ¿Es un error mío?",
                e, "React", "JavaScript");
        Respuesta r2 = respuesta(p2, diego,
                "Es StrictMode: en desarrollo React monta, desmonta y vuelve a montar para detectar efectos sin limpieza. En producción corre una sola vez. Agrega una función de limpieza con AbortController.",
                "useEffect(() => {\n  const c = new AbortController();\n  fetch(url, { signal: c.signal }).then(r => r.json()).then(setDatos);\n  return () => c.abort();\n}, [url]);",
                "javascript");
        for (Usuario v : List.of(ana, luis, carla, docente)) {
            votos.save(new Voto(v.getId(), r2.getId()));
        }
        r2.validar(carla);

        Pregunta p3 = pregunta(ana, "Diferencia entre LEFT JOIN e INNER JOIN",
                "No entiendo cuándo usar cada uno al consultar alumnos y sus notas.",
                e, "SQL", "MySQL");
        respuesta(p3, luis,
                "INNER JOIN devuelve solo los alumnos que tienen notas. LEFT JOIN devuelve todos los alumnos y deja NULL en las columnas de notas cuando no hay coincidencia.",
                "SELECT a.nombre, n.valor\nFROM alumno a\nLEFT JOIN nota n ON n.alumno_id = a.id;", "sql");

        pregunta(diego, "¿Cómo deshago el último commit sin perder los cambios?",
                "Hice commit con un archivo equivocado y todavía no hice push.", e, "Git");
        pregunta(luis, "Máscara de subred para 50 hosts", "¿Qué máscara uso si necesito 50 equipos en una subred?",
                e, "Redes");
        pregunta(carla, "Centrar un div vertical y horizontalmente",
                "Probé margin auto pero solo centra en horizontal.", e, "HTML y CSS");
        pregunta(ana, "List comprehension con condición en Python",
                "Quiero filtrar los números pares de una lista y elevarlos al cuadrado en una sola línea.", e, "Python");
        log.info("Datos de demostración cargados: 5 usuarios, contraseña demo12345");
    }

    private Pregunta pregunta(Usuario autor, String titulo, String contenido, Map<String, Etiqueta> e, String... tags) {
        Set<Etiqueta> set = new LinkedHashSet<>();
        for (String t : tags) {
            set.add(e.get(t));
        }
        return preguntas.save(new Pregunta(autor, titulo, contenido, set));
    }

    private Respuesta respuesta(Pregunta p, Usuario autor, String explicacion, String codigo, String lenguaje) {
        return respuestas.save(new Respuesta(p, autor, explicacion, codigo, lenguaje));
    }
}
