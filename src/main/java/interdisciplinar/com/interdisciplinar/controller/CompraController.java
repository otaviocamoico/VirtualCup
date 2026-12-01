
package interdisciplinar.com.interdisciplinar.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import interdisciplinar.com.interdisciplinar.dto.CompraForm;
import interdisciplinar.com.interdisciplinar.dto.IngressoCompraForm;
import interdisciplinar.com.interdisciplinar.entity.Compra;
import interdisciplinar.com.interdisciplinar.entity.Ingresso;
import interdisciplinar.com.interdisciplinar.entity.Partida;
import interdisciplinar.com.interdisciplinar.entity.Usuario;
import interdisciplinar.com.interdisciplinar.repository.UsuarioRepository;
import interdisciplinar.com.interdisciplinar.service.CompraService;
import interdisciplinar.com.interdisciplinar.service.IngressoService;
import interdisciplinar.com.interdisciplinar.service.PartidaService;

@Controller
@RequestMapping("/virtualcup/cliente/compras")
public class CompraController {

    private static final int QUANTIDADE_MAXIMA = 10;

    private final CompraService compraService;
    private final PartidaService partidaService;
    private final IngressoService ingressoService;
    private final UsuarioRepository usuarioRepository;

    public CompraController(
            CompraService compraService,
            PartidaService partidaService,
            IngressoService ingressoService,
            UsuarioRepository usuarioRepository) {

        this.compraService = compraService;
        this.partidaService = partidaService;
        this.ingressoService = ingressoService;
        this.usuarioRepository = usuarioRepository;
    }

    // =========================================
    // LISTAR PARTIDAS DISPONÍVEIS PARA COMPRA
    // =========================================

    @GetMapping("/partidas")
    public String listarPartidas(Model model) {

        model.addAttribute(
            "partidas",
            partidaService.findAll()
        );

        return "cliente/compras/selecionarPartida";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE COMPRA
    // =========================================

    @GetMapping("/nova/{idPartida}")
    public String novaCompra(
            @PathVariable("idPartida") Integer idPartida,
            @RequestParam(defaultValue = "1") Integer quantidade,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Partida> resultado =
                partidaService.findById(idPartida);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Partida não encontrada."
            );

            return "redirect:/virtualcup/cliente/compras/partidas";
        }

        if (quantidade == null
                || quantidade < 1
                || quantidade > QUANTIDADE_MAXIMA) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Selecione uma quantidade entre 1 e "
                        + QUANTIDADE_MAXIMA + " ingressos."
            );

            return "redirect:/virtualcup/cliente/compras/partidas";
        }

        CompraForm compraForm = new CompraForm();

        compraForm.setIdPartida(idPartida);

        // Cria a quantidade de formulários individuais
        // conforme a quantidade de ingressos escolhida
        List<IngressoCompraForm> ingressos = new ArrayList<>();

        for (int i = 0; i < quantidade; i++) {
            ingressos.add(new IngressoCompraForm());
        }

        compraForm.setIngressos(ingressos);

        model.addAttribute("partida", resultado.get());
        model.addAttribute("compraForm", compraForm);
        model.addAttribute("quantidade", quantidade);

        return "cliente/compras/formularioCompra";
    }

    // =========================================
    // CONFIRMAR COMPRA SIMULADA
    // =========================================

    @PostMapping("/confirmar")
    public String confirmarCompra(
            @ModelAttribute("compraForm") CompraForm compraForm,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (compraForm == null
                || compraForm.getIdPartida() == null
                || compraForm.getIngressos() == null
                || compraForm.getIngressos().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Informe os dados dos ingressos."
            );

            return "redirect:/virtualcup/cliente/compras/partidas";
        }

        int quantidade = compraForm.getIngressos().size();

        if (quantidade > QUANTIDADE_MAXIMA) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "A quantidade máxima permitida é de "
                        + QUANTIDADE_MAXIMA + " ingressos por compra."
            );

            return "redirect:/virtualcup/cliente/compras/partidas";
        }

        // =========================================
        // IDENTIFICAR USUÁRIO AUTENTICADO
        // =========================================

        if (authentication == null) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível identificar o usuário conectado."
            );

            return "redirect:/login";
        }

        Optional<Usuario> usuarioResultado =
                usuarioRepository.findByEmailUsuario(
                    authentication.getName()
                );

        if (usuarioResultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Usuário não encontrado."
            );

            return "redirect:/virtualcup/cliente/home";
        }

        Usuario usuario = usuarioResultado.get();

        // =========================================
        // BUSCAR PARTIDA SELECIONADA
        // =========================================

        Optional<Partida> partidaResultado =
                partidaService.findById(compraForm.getIdPartida());

        if (partidaResultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "A partida selecionada não foi encontrada."
            );

            return "redirect:/virtualcup/cliente/compras/partidas";
        }

        Partida partida = partidaResultado.get();

        // =========================================
        // PREPARAR INGRESSOS
        // =========================================

        List<Ingresso> ingressos = new ArrayList<>();

        for (IngressoCompraForm ingressoForm : compraForm.getIngressos()) {

            if (ingressoForm == null) {

                model.addAttribute(
                    "erro",
                    "Existem dados de ingresso inválidos."
                );

                model.addAttribute("partida", partida);

                return "cliente/compras/formularioCompra";
            }

            Ingresso ingresso = new Ingresso();

            ingresso.setPartida(partida);

            ingresso.setSetorIngresso(
                ingressoForm.getSetorIngresso()
            );

            ingresso.setAssentoIngresso(
                ingressoForm.getAssentoIngresso()
            );

            ingresso.setCategoriaIngresso(
                ingressoForm.getCategoriaIngresso()
            );

            // O preço, código, status e compra serão
            // definidos pelo CompraService.
            ingressos.add(ingresso);
        }

        // =========================================
        // REGISTRAR COMPRA
        // =========================================

        try {

            Compra compra = new Compra();

            compraService.registrarCompra(
                compra,
                ingressos,
                usuario
            );

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Compra simulada realizada com sucesso!"
            );

            return "redirect:/virtualcup/cliente/compras/historico";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                "erro",
                e.getMessage()
            );

            model.addAttribute("partida", partida);
            model.addAttribute("quantidade", quantidade);
            model.addAttribute("compraForm", compraForm);

            return "cliente/compras/formularioCompra";
        }
    }

    // =========================================
    // HISTÓRICO DE COMPRAS DO USUÁRIO
    // =========================================

    @GetMapping("/historico")
    public String historico(
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (authentication == null) {

            return "redirect:/login";
        }

        Optional<Usuario> usuarioResultado =
                usuarioRepository.findByEmailUsuario(
                    authentication.getName()
                );

        if (usuarioResultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível localizar seu cadastro."
            );

            return "redirect:/virtualcup/cliente/home";
        }

        Usuario usuario = usuarioResultado.get();

        List<Compra> compras =
                compraService.findByUsuarioId(usuario.getIdUsuario());

        // Organiza os ingressos associados a cada compra
        Map<Integer, List<Ingresso>> ingressosPorCompra =
                new LinkedHashMap<>();

        for (Compra compra : compras) {

            ingressosPorCompra.put(
                compra.getIdCompra(),
                ingressoService.findByCompraId(compra.getIdCompra())
            );
        }

        model.addAttribute("compras", compras);

        model.addAttribute(
            "ingressosPorCompra",
            ingressosPorCompra
        );

        return "cliente/compras/historicoCompras";
    }

}
