
package interdisciplinar.com.interdisciplinar.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SelecaoImagemService {

    private static final long TAMANHO_MAXIMO = 5 * 1024 * 1024;

    private final Path diretorio = Paths.get("uploads", "selecoes")
            .toAbsolutePath()
            .normalize();

    // =========================================
    // SALVAR ESCUDO
    // =========================================

    public String salvar(MultipartFile arquivo) throws IOException {

        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException(
                "Selecione um escudo para a seleção."
            );
        }

        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                "O escudo não pode ultrapassar 5 MB."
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

        // Gera um nome exclusivo para o escudo
        String nomeArquivo = UUID.randomUUID().toString() + extensao;

        Path destino = diretorio.resolve(nomeArquivo).normalize();

        if (!destino.startsWith(diretorio)) {
            throw new IllegalArgumentException(
                "Caminho de arquivo inválido."
            );
        }

        // Copia o escudo para a pasta de armazenamento
        try (InputStream entrada = arquivo.getInputStream()) {
            Files.copy(entrada, destino);
        }

        return nomeArquivo;
    }

    // =========================================
    // EXCLUIR ESCUDO
    // =========================================

    public boolean excluir(String nomeArquivo) {

        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            return true;
        }

        // Impede que o nome seja utilizado para acessar outras pastas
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
