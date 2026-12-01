package sau.soporte.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import sau.soporte.exception.NoAutenticadoException;

@Component
public class AuthInterceptor implements HandlerInterceptor{
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler){
        String metodo = req.getMethod();
        String ruta = req.getRequestURI();
        if ("OPTIONS".equals(metodo) || "GET".equals(metodo) || ruta.startsWith("/api/auth/") || ("POST".equals(metodo) && "/api/incidentes".equals(ruta))){
            return true;
        }
        var session = req.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("sau"))){
            throw new NoAutenticadoException("Ingresa la contraseña para continuar");
        }
        return true;
    }
}
