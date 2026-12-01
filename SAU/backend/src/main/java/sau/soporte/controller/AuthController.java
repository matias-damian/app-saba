package sau.soporte.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import sau.soporte.dto.Requests.LoginRequest;
import sau.soporte.exception.NoAutenticadoException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController{
    @Value("${sau.password}")
    private String password;

    @PostMapping("/login")
    public Map<String, Boolean> login(@RequestBody LoginRequest r, HttpSession session){
        if (!password.equals(r.password())){
            throw new NoAutenticadoException("Contraseña incorrecta");
        }
        session.setAttribute("sau", true);
        return Map.of("autenticado", true);
    }

    @GetMapping("/me")
    public Map<String, Boolean> me(HttpSession session){
        return Map.of("autenticado", Boolean.TRUE.equals(session.getAttribute("sau")));
    }

    @PostMapping("/logout")
    public void logout(HttpSession session){
        session.invalidate();
    }
}
