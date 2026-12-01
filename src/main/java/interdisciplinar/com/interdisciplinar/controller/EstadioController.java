
package interdisciplinar.com.interdisciplinar.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

import interdisciplinar.com.interdisciplinar.entity.Estadio;
import interdisciplinar.com.interdisciplinar.service.EstadioService;
import interdisciplinar.com.interdisciplinar.service.EstadioImagemService;

@Controller
@RequestMapping("/estadios")
public class EstadioController {

    private final EstadioService estadioService;
    private final EstadioImagemService estadioImagemService;

    public EstadioController(
            EstadioService estadioService,
            EstadioImagemService estadioImagemService) {

        this.estadioService = estadioService;
        this.estadioImagemService = estadioImagemService;
    }

    // =========================================
    // CADASTRAR ESTÁDIO
    // =========================================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute("estadio") Estadio estadio,
            @RequestParam(value = "arquivoImagem", required = false)
            MultipartFile arquivoImagem,
            RedirectAttributes redirectAttributes) {

        try {

            // Salva a fotografia, caso tenha sido selecionada
            if (arquivoImagem != null && !arquivoImagem.isEmpty()) {

                String nomeImagem = estadioImagemService.salvar(arquivoImagem);

                estadio.setImagemEstadio(nomeImagem);
            }

            estadioService.save(estadio);

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Estádio cadastrado com sucesso!"
            );

            return "redirect:/estadios/listar";

        } catch (IOException | IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "erro",
                e.getMessage()
            );

            return "redirect:/estadios/criar";
        }
    }

    // =========================================
    // LISTAR ESTÁDIOS
    // =========================================

    @GetMapping("/listar")
    public String listar(Model model) {

        List<Estadio> estadios = estadioService.findAll();

        model.addAttribute("estadios", estadios);

        return "estadio/listarEstadios";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE CADASTRO
    // =========================================

    @GetMapping("/criar")
    public String criarForm(Model model) {

        model.addAttribute("estadio", new Estadio());
        model.addAttribute("modoEdicao", false);

        return "estadio/formularioEstadio";
    }

    // =========================================
    // ABRIR FORMULÁRIO DE EDIÇÃO
    // =========================================

    @GetMapping("/{id}/editar")
    public String editarForm(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Estadio> resultado = estadioService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Estádio não encontrado."
            );

            return "redirect:/estadios/listar";
        }

        model.addAttribute("estadio", resultado.get());
        model.addAttribute("modoEdicao", true);

        return "estadio/formularioEstadio";
    }

    // =========================================
    // ATUALIZAR ESTÁDIO
    // =========================================

    @PostMapping("/{id}/atualizar")
    public String atualizar(
            @PathVariable("id") Integer id,
            @ModelAttribute("estadio") Estadio estadio,
            @RequestParam(value = "arquivoImagem", required = false)
            MultipartFile arquivoImagem,
            RedirectAttributes redirectAttributes) {

        Optional<Estadio> resultado = estadioService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível atualizar: estádio não encontrado."
            );

            return "redirect:/estadios/listar";
        }

        Estadio estadioAtual = resultado.get();

        // Atualiza os dados cadastrais
        estadioAtual.setNomeEstadio(estadio.getNomeEstadio());
        estadioAtual.setPaisEstadio(estadio.getPaisEstadio());
        estadioAtual.setCidadeEstadio(estadio.getCidadeEstadio());
        estadioAtual.setCapacidadeEstadio(estadio.getCapacidadeEstadio());

        String imagemAntiga = estadioAtual.getImagemEstadio();
        String novaImagem = null;

        try {

            // Substitui a imagem somente se um novo arquivo foi selecionado
            if (arquivoImagem != null && !arquivoImagem.isEmpty()) {

                novaImagem = estadioImagemService.salvar(arquivoImagem);

                estadioAtual.setImagemEstadio(novaImagem);
            }

            estadioService.save(estadioAtual);

            // Remove a imagem anterior somente depois de salvar a atualização
            if (novaImagem != null
                    && imagemAntiga != null
                    && !imagemAntiga.isBlank()) {

                estadioImagemService.excluir(imagemAntiga);
            }

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Estádio atualizado com sucesso!"
            );

            return "redirect:/estadios/listar";

        } catch (IOException | IllegalArgumentException e) {

            // Remove a nova imagem caso ocorra uma falha no processamento
            if (novaImagem != null) {
                estadioImagemService.excluir(novaImagem);
            }

            redirectAttributes.addFlashAttribute(
                "erro",
                e.getMessage()
            );

            return "redirect:/estadios/" + id + "/editar";
        }
    }

    // =========================================
    // SALVAR IMAGEM
    // =========================================

    private String salvarImagem(MultipartFile imagem) throws IOException {

        if (imagem.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                "A imagem deve ter no máximo 5 MB."
            );
        }

        String tipo = imagem.getContentType();
        String extensao;

        if ("image/jpeg".equals(tipo)) {
            extensao = ".jpg";
        } else if ("image/png".equals(tipo)) {
            extensao = ".png";
        } else if ("image/webp".equals(tipo)) {
            extensao = ".webp";
        } else {
            throw new IllegalArgumentException(
                "Formato de imagem inválido."
            );
        }

        String nomeArquivo = UUID.randomUUID() + extensao;

        Path pasta = Paths.get("uploads/estadios");

        Files.createDirectories(pasta);

        Path caminho = pasta.resolve(nomeArquivo);

        Files.copy(imagem.getInputStream(), caminho);

        return "/imagens/estadios/" + nomeArquivo;
    }

    // =========================================
    // EXCLUIR ESTÁDIO
    // =========================================

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {

        Optional<Estadio> resultado = estadioService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível excluir: estádio não encontrado."
            );

            return "redirect:/estadios/listar";
        }

        try {

            // Exclui primeiro o registro do banco
            estadioService.deleteById(id);

            // Depois remove a fotografia correspondente
            estadioImagemService.excluir(resultado.get().getImagemEstadio());

            redirectAttributes.addFlashAttribute(
                "mensagem",
                "Estádio excluído com sucesso!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "erro",
                e.getMessage()
            );

        }

        return "redirect:/estadios/listar";
    }

    // =========================================
// LISTAR ESTÁDIOS PARA OS CLIENTES
// =========================================

@GetMapping("/cliente")
public String listarCliente(Model model) {

    List<Estadio> estadios = estadioService.findAll();

    model.addAttribute("estadios", estadios);

    return "cliente/listarEstadiosCliente";
}

}

