package co.edu.universidad.restauranteapp.controllers;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AccesoFiltro extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String area = areaProtegida(path, request.getMethod());
        boolean permisoAdminSoloLectura = area != null && area.equals("bodega") && request.getMethod().equals("GET") &&
                (path.equals("/api/insumos") || path.startsWith("/api/insumos/") || path.equals("/api/recetas") || path.startsWith("/api/recetas/")) &&
                Boolean.TRUE.equals(request.getSession().getAttribute("ACCESO_ADMINISTRACION"));
        if (area == null || permisoAdminSoloLectura || Boolean.TRUE.equals(request.getSession().getAttribute("ACCESO_" + area.toUpperCase()))) {
            chain.doFilter(request, response);
            return;
        }
        if (path.startsWith("/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"Debes ingresar la contraseña del área para continuar.\"}");
        } else {
            response.sendRedirect("/acceso.html?area=" + area + "&destino=" + java.net.URLEncoder.encode(path + (request.getQueryString() == null ? "" : "?" + request.getQueryString()), java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    private String areaProtegida(String path, String method) {
        if (path.equals("/administracion.html") || path.equals("/clientes.html") || path.startsWith("/api/administracion/")) return "administracion";
        if (path.equals("/bodega.html") || path.equals("/categorias.html")) return "bodega";
        if (path.startsWith("/api/insumos") || path.startsWith("/api/recetas") || path.startsWith("/api/movimientos-inventario")) return "bodega";
        if (path.startsWith("/api/categorias") || (!method.equals("GET") && path.startsWith("/api/productos"))) return "bodega";
        return null;
    }
}
