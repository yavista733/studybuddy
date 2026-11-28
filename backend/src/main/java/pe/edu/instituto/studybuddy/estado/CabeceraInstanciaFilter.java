package pe.edu.instituto.studybuddy.estado;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Agrega X-Instancia a cada respuesta para ver el balanceo de carga desde el navegador. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CabeceraInstanciaFilter extends OncePerRequestFilter {

    public static final String CABECERA = "X-Instancia";

    private final InfoInstancia info;

    public CabeceraInstanciaFilter(InfoInstancia info) {
        this.info = info;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain cadena)
            throws ServletException, IOException {
        res.setHeader(CABECERA, info.etiqueta());
        cadena.doFilter(req, res);
    }
}
