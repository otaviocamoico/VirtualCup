
package interdisciplinar.com.interdisciplinar.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import interdisciplinar.com.interdisciplinar.repository.UsuarioRepository;
import interdisciplinar.com.interdisciplinar.service.EstadioService;
import interdisciplinar.com.interdisciplinar.service.SelecaoService;
import interdisciplinar.com.interdisciplinar.service.PartidaService;

@Controller
@RequestMapping("/virtualcup")
public class VirtualCupController {

    private final UsuarioRepository usuarioRepository;
    private final EstadioService estadioService;
    private final SelecaoService selecaoService;
    private final PartidaService partidaService;

    public VirtualCupController(
            UsuarioRepository usuarioRepository,
            EstadioService estadioService,
            SelecaoService selecaoService,
            PartidaService partidaService) {

        this.usuarioRepository = usuarioRepository;
        this.estadioService = estadioService;
        this.selecaoService = selecaoService;
        this.partidaService = partidaService;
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
    // CONSULTAR SELEÇÕES - USUÁRIO COMUM
    // =========================================

    @GetMapping("/cliente/selecoes")
    public String listarSelecoesCliente(Model model) {

        model.addAttribute(
            "selecoes",
            selecaoService.findAll()
        );

        return "cliente/listarSelecoes";
    }

    // =========================================
    // CONSULTAR PARTIDAS - USUÁRIO COMUM
    // =========================================

    @GetMapping("/cliente/partidas")
    public String listarPartidasCliente(Model model) {

        model.addAttribute(
            "partidas",
            partidaService.findAll()
        );

        return "cliente/listarPartidas";
    }

    // =========================================
    // PÁGINA INICIAL DO ADMINISTRADOR
    // =========================================

    @GetMapping("/admin/home")
    public String homeAdmin() {
        return "administrador/homeAdmin";
    }

}
