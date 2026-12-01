
package interdisciplinar.com.interdisciplinar.controller;

import java.io.IOException;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import interdisciplinar.com.interdisciplinar.entity.Selecao;
import interdisciplinar.com.interdisciplinar.service.SelecaoService;
import interdisciplinar.com.interdisciplinar.service.SelecaoImagemService;

@Controller
@RequestMapping("/selecoes")
public class SelecaoController {

    private final SelecaoService selecaoService;
    private final SelecaoImagemService selecaoImagemService;

    public SelecaoController(
            SelecaoService selecaoService,
            SelecaoImagemService selecaoImagemService) {

        this.selecaoService = selecaoService;
        this.selecaoImagemService = selecaoImagemService;
    }

    // =========================================
    // CADASTRAR SELEÇÃO
    // =========================================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute("selecao") Selecao selecao,
            @RequestParam(value = "arquivoLogo", required = false)
            MultipartFile arquivoLogo,
            RedirectAttributes redirectAttributes) {

        try {

            // Salva o escudo, caso tenha sido selecionado
            if (arquivoLogo != null && !arquivoLogo.isEmpty()) {

                String nomeLogo = selecaoImagemService.salvar(arquivoLogo);

                selecao.setLogoSelecao(nomeLogo);
            }

            selecaoService.save(selecao);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Seleção cadastrada com sucesso!"
            );

            return "redirect:/selecoes/listar";

        } catch (IOException | IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "erro",
                e.getMessage()
            );

            return "redirect:/selecoes/criar";
        }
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
            @RequestParam(value = "arquivoLogo", required = false)
            MultipartFile arquivoLogo,
            RedirectAttributes redirectAttributes) {

        Optional<Selecao> resultado = selecaoService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível atualizar: seleção não encontrada."
            );

            return "redirect:/selecoes/listar";
        }

        Selecao selecaoAtual = resultado.get();

        // Atualiza os dados cadastrais
        selecaoAtual.setNomeSelecao(selecao.getNomeSelecao());
        selecaoAtual.setPaisSelecao(selecao.getPaisSelecao());

        // Guarda o nome do escudo atualmente cadastrado
        String logoAntigo = selecaoAtual.getLogoSelecao();
        String novoLogo = null;

        try {

            // Substitui o escudo somente se um novo arquivo foi selecionado
            if (arquivoLogo != null && !arquivoLogo.isEmpty()) {

                novoLogo = selecaoImagemService.salvar(arquivoLogo);

                selecaoAtual.setLogoSelecao(novoLogo);
            }

            selecaoService.save(selecaoAtual);

            // Remove o escudo anterior somente depois de salvar a atualização
            if (novoLogo != null
                    && logoAntigo != null
                    && !logoAntigo.isBlank()) {

                selecaoImagemService.excluir(logoAntigo);
            }

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Seleção atualizada com sucesso!"
            );

            return "redirect:/selecoes/listar";

        } catch (IOException | IllegalArgumentException e) {

            // Remove o novo arquivo caso ocorra uma falha no processamento
            if (novoLogo != null) {
                selecaoImagemService.excluir(novoLogo);
            }

            redirectAttributes.addFlashAttribute(
                "erro",
                e.getMessage()
            );

            return "redirect:/selecoes/" + id + "/editar";
        }
    }

    // =========================================
    // EXCLUIR SELEÇÃO
    // =========================================

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {

        Optional<Selecao> resultado = selecaoService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível excluir: seleção não encontrada."
            );

            return "redirect:/selecoes/listar";
        }

        try {

            // Exclui primeiro o registro do banco
            selecaoService.deleteById(id);

            // Depois remove o escudo correspondente
            selecaoImagemService.excluir(resultado.get().getLogoSelecao());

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
