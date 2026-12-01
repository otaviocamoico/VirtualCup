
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

import interdisciplinar.com.interdisciplinar.entity.Estadio;
import interdisciplinar.com.interdisciplinar.service.EstadioService;

@Controller
@RequestMapping("/estadios")
public class EstadioController {

    private final EstadioService estadioService;

    public EstadioController(EstadioService estadioService) {
        this.estadioService = estadioService;
    }

    // =========================================
    // CADASTRAR ESTÁDIO
    // =========================================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute("estadio") Estadio estadio,
            @RequestParam(value = "imagem", required = false) MultipartFile imagem,
            RedirectAttributes redirectAttributes) throws IOException {

        if (imagem != null && !imagem.isEmpty()) {
            estadio.setImagemEstadio(salvarImagem(imagem));
        }

        estadioService.save(estadio);

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Estádio cadastrado com sucesso!"
        );

        return "redirect:/estadios/listar";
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
            @RequestParam(value = "imagem", required = false) MultipartFile imagem,
            RedirectAttributes redirectAttributes) throws IOException {

        Optional<Estadio> resultado = estadioService.findById(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível atualizar: estádio não encontrado."
            );

            return "redirect:/estadios/listar";
        }

        Estadio estadioExistente = resultado.get();

        estadioExistente.setNomeEstadio(estadio.getNomeEstadio());
        estadioExistente.setPaisEstadio(estadio.getPaisEstadio());
        estadioExistente.setCidadeEstadio(estadio.getCidadeEstadio());
        estadioExistente.setCapacidadeEstadio(estadio.getCapacidadeEstadio());

        // Preserva a imagem antiga caso nenhuma nova seja selecionada
        if (imagem != null && !imagem.isEmpty()) {
            estadioExistente.setImagemEstadio(salvarImagem(imagem));
        }

        estadioService.save(estadioExistente);

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Estádio atualizado com sucesso!"
        );

        return "redirect:/estadios/listar";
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

        if (!estadioService.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                "erro",
                "Não foi possível excluir: estádio não encontrado."
            );

            return "redirect:/estadios/listar";
        }

        try {

            estadioService.deleteById(id);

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

