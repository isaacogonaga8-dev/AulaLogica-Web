package ec.edu.uta.aulalogica.controller;

import ec.edu.uta.aulalogica.service.AulaLogicaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class AulaLogicaController {

    private final AulaLogicaService service;
    private final Map<String, String> usuarios = new ConcurrentHashMap<>();
    private final Map<String, Set<Integer>> progresoUsuarios = new ConcurrentHashMap<>();

    public AulaLogicaController(AulaLogicaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String inicio(Model model, HttpSession session) {
        String usuarioActual = (String) session.getAttribute("usuario");
        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("completados", usuarioActual != null
                ? progresoUsuarios.getOrDefault(usuarioActual, Set.of())
                : Set.of());
        model.addAttribute("modulos", service.obtenerModulos());
        model.addAttribute("practicas", service.obtenerPracticas());
        model.addAttribute("preguntas", service.obtenerEvaluacion());
        model.addAttribute("glosario", service.obtenerGlosario());
        return "index";
    }

    @PostMapping("/api/practica/validar")
    @ResponseBody
    public Map<String, Object> validarPractica(@RequestParam int id, @RequestParam String respuesta, HttpSession session) {
        String mensaje = service.validarPractica(id, respuesta);
        boolean correcto = mensaje.startsWith("¡Correcto!");
        String usuario = (String) session.getAttribute("usuario");
        if (correcto && usuario != null) {
            progresoUsuarios.computeIfAbsent(usuario, k -> ConcurrentHashMap.newKeySet()).add(id);
        }
        return Map.of("mensaje", mensaje, "correcto", correcto);
    }

    @PostMapping("/api/auth/registro")
    @ResponseBody
    public Map<String, Object> registrar(@RequestParam String username, @RequestParam String password, HttpSession session) {
        String user = username.trim();
        if (user.isEmpty() || password.trim().isEmpty()) {
            return Map.of("ok", false, "error", "Completa usuario y contraseña.");
        }
        if (usuarios.containsKey(user)) {
            return Map.of("ok", false, "error", "Ese nombre de usuario ya está registrado.");
        }
        usuarios.put(user, password);
        progresoUsuarios.put(user, ConcurrentHashMap.newKeySet());
        session.setAttribute("usuario", user);
        return Map.of("ok", true, "usuario", user, "completados", List.of());
    }

    @PostMapping("/api/auth/login")
    @ResponseBody
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        String user = username.trim();
        if (!usuarios.containsKey(user) || !usuarios.get(user).equals(password)) {
            return Map.of("ok", false, "error", "Usuario o contraseña incorrectos.");
        }
        session.setAttribute("usuario", user);
        return Map.of("ok", true, "usuario", user, "completados", progresoUsuarios.getOrDefault(user, Set.of()));
    }

    @PostMapping("/api/auth/logout")
    @ResponseBody
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return Map.of("ok", true);
    }
}
