
package interdisciplinar.com.interdisciplinar.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import interdisciplinar.com.interdisciplinar.repository.UsuarioRepository;
import interdisciplinar.com.interdisciplinar.service.EstadioService;

@Controller
@RequestMapping("/virtualcup")
public class VirtualCupController {

    private final UsuarioRepository usuarioRepository;
    private final EstadioService estadioService;

    public VirtualCupController(
            UsuarioRepository usuarioRepository,
            EstadioService estadioService) {

        this.usuarioRepository = usuarioRepository;
        this.estadioService = estadioService;
    }

    // =========================================
    // PÁGINA INICIAL
    // =========================================

    @GetMapping
    public String index() {
        return "index";
    }

    // =========================================
    // PÁGINA INICIAL DO USUÁRIO COMUM
    // =========================================

    @GetMapping("/cliente/home")
    public String homeCliente(
            Authentication authentication,
            Model model) {

        usuarioRepository.findByEmailUsuario(authentication.getName())
                .ifPresent(usuario ->
                        model.addAttribute(
                            "nomeUsuario",
                            usuario.getNomeUsuario()
                        )
                );

        return "cliente/homeCliente";
    }

    // =========================================
    // CONSULTAR ESTÁDIOS - USUÁRIO COMUM
    // =========================================

    @GetMapping("/cliente/estadios")
    public String listarEstadiosCliente(Model model) {

        model.addAttribute(
            "estadios",
            estadioService.findAll()
        );

        return "cliente/listarEstadios";
    }

    // =========================================
    // PÁGINA INICIAL DO ADMINISTRADOR
    // =========================================

    @GetMapping("/admin/home")
    public String homeAdmin() {
        return "administrador/homeAdmin";
    }

}
