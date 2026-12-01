package interdisciplinar.com.interdisciplinar.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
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
            @RequestParam(value = "bandeira", required = false) MultipartFile bandeira,
            RedirectAttributes redirectAttributes) {

        try {
            String caminhoImagem = salvarBandeira(bandeira);

            if (caminhoImagem != null) {
                selecao.setBandeiraSelecao(caminhoImagem);
            }

            selecaoService.save(selecao);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Seleção cadastrada com sucesso!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/selecoes/criar";

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível salvar a bandeira."
            );
            return "redirect:/selecoes/criar";
        }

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
            @ModelAttribute("selecao") Selecao selecaoFormulario,
            @RequestParam(value = "bandeira", required = false) MultipartFile bandeira,
            RedirectAttributes redirectAttributes) {

        Optional<Selecao> resultado = selecaoService.findById(id);

        if (resultado.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível atualizar: seleção não encontrada."
            );

            return "redirect:/selecoes/listar";
        }

        try {
            // Recupera a seleção existente para preservar sua bandeira
            Selecao selecao = resultado.get();

            selecao.setNomeSelecao(selecaoFormulario.getNomeSelecao());
            selecao.setPaisSelecao(selecaoFormulario.getPaisSelecao());

            String caminhoImagem = salvarBandeira(bandeira);

            // Só troca a bandeira se uma nova imagem for enviada
            if (caminhoImagem != null) {
                selecao.setBandeiraSelecao(caminhoImagem);
            }

            selecaoService.save(selecao);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Seleção atualizada com sucesso!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/selecoes/" + id + "/editar";

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível salvar a nova bandeira."
            );
            return "redirect:/selecoes/" + id + "/editar";
        }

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

    // =========================================
    // SALVAR BANDEIRA
    // =========================================

    private String salvarBandeira(MultipartFile bandeira) throws IOException {

        if (bandeira == null || bandeira.isEmpty()) {
            return null;
        }

        if (bandeira.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                "A bandeira deve ter no máximo 5 MB."
            );
        }

        String tipo = bandeira.getContentType();
        String extensao;

        if ("image/jpeg".equals(tipo)) {
            extensao = ".jpg";
        } else if ("image/png".equals(tipo)) {
            extensao = ".png";
        } else if ("image/webp".equals(tipo)) {
            extensao = ".webp";
        } else {
            throw new IllegalArgumentException(
                "Formato inválido. Envie uma imagem JPG, PNG ou WEBP."
            );
        }

        Path diretorio = Paths.get("uploads", "selecoes").toAbsolutePath();

        Files.createDirectories(diretorio);

        String nomeArquivo = UUID.randomUUID() + extensao;

        Path caminhoArquivo = diretorio.resolve(nomeArquivo);

        Files.copy(bandeira.getInputStream(), caminhoArquivo);

        return "/imagens/selecoes/" + nomeArquivo;
    }
    
    @GetMapping("/cliente")
public String listarCliente(Model model) {

    List<Selecao> selecoes = selecaoService.findAll();

    model.addAttribute("selecoes", selecoes);

    return "cliente/listarSelecoesCliente";
}
}