
package interdisciplinar.com.interdisciplinar.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import interdisciplinar.com.interdisciplinar.entity.Selecao;
import interdisciplinar.com.interdisciplinar.service.SelecaoService;

@Controller
@RequestMapping("/selecoes")
public class SelecaoController {

    private final SelecaoService selecaoService;

    public SelecaoController(SelecaoService selecaoService) {
        this.selecaoService = selecaoService;
    }

    // =========================================
    // CADASTRAR SELEÇÃO
    // =========================================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute("selecao") Selecao selecao,
            RedirectAttributes redirectAttributes) {

        selecaoService.save(selecao);

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Seleção cadastrada com sucesso!"
        );

        return "redirect:/selecoes/listar";
    }

    // =========================================
    // LISTAR SELEÇÕES
    // =========================================

    @GetMapping("/listar")
    public String listar(Model model) {

        List<Selecao> selecoes = selecaoService.findAll();

        model.addAttribute("selecoes", selecoes);

        return "selecao/listarSelecoes";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE CADASTRO
    // =========================================

    @GetMapping("/criar")
    public String criarForm(Model model) {

        model.addAttribute("selecao", new Selecao());
        model.addAttribute("modoEdicao", false);

        return "selecao/formularioSelecao";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE EDIÇÃO
    // =========================================

    @GetMapping("/{id}/editar")
    public String editarForm(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Selecao> resultado = selecaoService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Seleção não encontrada."
            );

            return "redirect:/selecoes/listar";
        }

        model.addAttribute("selecao", resultado.get());
        model.addAttribute("modoEdicao", true);

        return "selecao/formularioSelecao";
    }

    // =========================================
    // ATUALIZAR SELEÇÃO
    // =========================================

    @PostMapping("/{id}/atualizar")
    public String atualizar(
            @PathVariable("id") Integer id,
            @ModelAttribute("selecao") Selecao selecao,
            RedirectAttributes redirectAttributes) {

        if (!selecaoService.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível atualizar: seleção não encontrada."
            );

            return "redirect:/selecoes/listar";
        }

        // Preserva o ID do registro que será atualizado
        selecao.setIdSelecao(id);

        selecaoService.save(selecao);

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Seleção atualizada com sucesso!"
        );

        return "redirect:/selecoes/listar";
    }

    // =========================================
    // EXCLUIR SELEÇÃO
    // =========================================

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {

        if (!selecaoService.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível excluir: seleção não encontrada."
            );

            return "redirect:/selecoes/listar";
        }

        try {

            selecaoService.deleteById(id);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Seleção excluída com sucesso!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "erro",
                e.getMessage()
            );

        }

        return "redirect:/selecoes/listar";
    }

}
