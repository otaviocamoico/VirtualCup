
package interdisciplinar.com.interdisciplinar.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EstadioImagemService {

    private static final long TAMANHO_MAXIMO = 5 * 1024 * 1024;

    private final Path diretorio = Paths.get("uploads", "estadios")
            .toAbsolutePath()
            .normalize();

    // =========================================
    // SALVAR IMAGEM
    // =========================================

    public String salvar(MultipartFile arquivo) throws IOException {

        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException(
                "Selecione uma fotografia para o estádio."
            );
        }

        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                "A imagem não pode ultrapassar 5 MB."
            );
        }

        String tipoImagem = arquivo.getContentType();

        String extensao;

        if ("image/jpeg".equalsIgnoreCase(tipoImagem)) {
            extensao = ".jpg";

        } else if ("image/png".equalsIgnoreCase(tipoImagem)) {
            extensao = ".png";

        } else if ("image/webp".equalsIgnoreCase(tipoImagem)) {
            extensao = ".webp";

        } else {
            throw new IllegalArgumentException(
                "Formato inválido. Utilize JPG, PNG ou WEBP."
            );
        }

        // Cria o diretório caso ainda não exista
        Files.createDirectories(diretorio);

        // Gera um nome exclusivo para a imagem
        String nomeArquivo = UUID.randomUUID().toString() + extensao;

        Path destino = diretorio.resolve(nomeArquivo).normalize();

        if (!destino.startsWith(diretorio)) {
            throw new IllegalArgumentException(
                "Caminho de arquivo inválido."
            );
        }

        // Copia a imagem para a pasta de armazenamento
        Files.copy(arquivo.getInputStream(), destino);

        return nomeArquivo;
    }

    // =========================================
    // EXCLUIR IMAGEM
    // =========================================

    public boolean excluir(String nomeArquivo) {

        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            return true;
        }

        // Impede que o nome do arquivo seja utilizado
        // para acessar outras pastas do computador
        Path destino = diretorio.resolve(nomeArquivo).normalize();

        if (!destino.startsWith(diretorio)
                || !destino.getFileName().toString().equals(nomeArquivo)) {
            return false;
        }

        try {

            Files.deleteIfExists(destino);

            return true;

        } catch (IOException e) {

            return false;
        }
    }

}
