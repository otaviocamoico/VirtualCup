
package interdisciplinar.com.interdisciplinar.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import interdisciplinar.com.interdisciplinar.entity.Partida;
import interdisciplinar.com.interdisciplinar.service.PartidaService;
import interdisciplinar.com.interdisciplinar.service.EstadioService;
import interdisciplinar.com.interdisciplinar.service.SelecaoService;

@Controller
@RequestMapping("/partidas")
public class PartidaController {

    private final PartidaService partidaService;
    private final EstadioService estadioService;
    private final SelecaoService selecaoService;

    public PartidaController(
            PartidaService partidaService,
            EstadioService estadioService,
            SelecaoService selecaoService) {

        this.partidaService = partidaService;
        this.estadioService = estadioService;
        this.selecaoService = selecaoService;
    }

    // =========================================
    // CADASTRAR PARTIDA
    // =========================================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute("partida") Partida partida,
            @RequestParam(value = "estadioId", required = false) Integer estadioId,
            @RequestParam(value = "selecaoAId", required = false) Integer selecaoAId,
            @RequestParam(value = "selecaoBId", required = false) Integer selecaoBId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            definirRelacionamentos(
                partida,
                estadioId,
                selecaoAId,
                selecaoBId
            );

            partidaService.save(partida);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Partida cadastrada com sucesso!"
            );

            return "redirect:/partidas/listar";

        } catch (IllegalArgumentException e) {

            model.addAttribute("erro", e.getMessage());
            model.addAttribute("modoEdicao", false);

            carregarDadosFormulario(
                model,
                estadioId,
                selecaoAId,
                selecaoBId
            );

            return "partida/formularioPartida";
        }
    }

    // =========================================
    // LISTAR PARTIDAS
    // =========================================

    @GetMapping("/listar")
    public String listar(Model model) {

        List<Partida> partidas = partidaService.findAll();

        model.addAttribute("partidas", partidas);

        return "partida/listarPartidas";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE CADASTRO
    // =========================================

    @GetMapping("/criar")
    public String criarForm(Model model) {

        model.addAttribute("partida", new Partida());
        model.addAttribute("modoEdicao", false);

        carregarDadosFormulario(model, null, null, null);

        return "partida/formularioPartida";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE EDIÇÃO
    // =========================================

    @GetMapping("/{id}/editar")
    public String editarForm(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Partida> resultado = partidaService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Partida não encontrada."
            );

            return "redirect:/partidas/listar";
        }

        Partida partida = resultado.get();

        model.addAttribute("partida", partida);
        model.addAttribute("modoEdicao", true);

        carregarDadosFormulario(
            model,
            partida.getEstadio().getIdEstadio(),
            partida.getSelecaoA().getIdSelecao(),
            partida.getSelecaoB().getIdSelecao()
        );

        return "partida/formularioPartida";
    }

    // =========================================
    // ATUALIZAR PARTIDA
    // =========================================

    @PostMapping("/{id}/atualizar")
    public String atualizar(
            @PathVariable("id") Integer id,
            @ModelAttribute("partida") Partida partida,
            @RequestParam(value = "estadioId", required = false) Integer estadioId,
            @RequestParam(value = "selecaoAId", required = false) Integer selecaoAId,
            @RequestParam(value = "selecaoBId", required = false) Integer selecaoBId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!partidaService.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível atualizar: partida não encontrada."
            );

            return "redirect:/partidas/listar";
        }

        try {

            partida.setIdPartida(id);

            definirRelacionamentos(
                partida,
                estadioId,
                selecaoAId,
                selecaoBId
            );

            partidaService.save(partida);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Partida atualizada com sucesso!"
            );

            return "redirect:/partidas/listar";

        } catch (IllegalArgumentException e) {

            model.addAttribute("erro", e.getMessage());
            model.addAttribute("modoEdicao", true);

            carregarDadosFormulario(
                model,
                estadioId,
                selecaoAId,
                selecaoBId
            );

            return "partida/formularioPartida";
        }
    }

    // =========================================
    // EXCLUIR PARTIDA
    // =========================================

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {

        if (!partidaService.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível excluir: partida não encontrada."
            );

            return "redirect:/partidas/listar";
        }

        partidaService.deleteById(id);

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Partida excluída com sucesso!"
        );

        return "redirect:/partidas/listar";
    }

    // =========================================
    // DEFINIR RELACIONAMENTOS DA PARTIDA
    // =========================================

    private void definirRelacionamentos(
            Partida partida,
            Integer estadioId,
            Integer selecaoAId,
            Integer selecaoBId) {

        if (estadioId == null) {
            throw new IllegalArgumentException(
                "É obrigatório selecionar um estádio."
            );
        }

        if (selecaoAId == null) {
            throw new IllegalArgumentException(
                "É obrigatório selecionar a seleção A."
            );
        }

        if (selecaoBId == null) {
            throw new IllegalArgumentException(
                "É obrigatório selecionar a seleção B."
            );
        }

        partida.setEstadio(
            estadioService.findById(estadioId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Estádio não encontrado."
                ))
        );

        partida.setSelecaoA(
            selecaoService.findById(selecaoAId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Seleção A não encontrada."
                ))
        );

        partida.setSelecaoB(
            selecaoService.findById(selecaoBId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Seleção B não encontrada."
                ))
        );
    }

    // =========================================
    // CARREGAR DADOS DOS FORMULÁRIOS
    // =========================================

    private void carregarDadosFormulario(
            Model model,
            Integer estadioSelecionadoId,
            Integer selecaoASelecionadaId,
            Integer selecaoBSelecionadaId) {

        model.addAttribute(
            "estadios",
            estadioService.findAll()
        );

        model.addAttribute(
            "selecoes",
            selecaoService.findAll()
        );

        model.addAttribute(
            "estadioSelecionadoId",
            estadioSelecionadoId
        );

        model.addAttribute(
            "selecaoASelecionadaId",
            selecaoASelecionadaId
        );

        model.addAttribute(
            "selecaoBSelecionadaId",
            selecaoBSelecionadaId
        );
    }

    // =========================================
// LISTAR PARTIDAS PARA CLIENTES
// =========================================

@GetMapping("/cliente")
public String listarCliente(Model model) {

    List<Partida> partidas = partidaService.findAll();

    model.addAttribute("partidas", partidas);

    return "cliente/listarPartidasCliente";
}

}
