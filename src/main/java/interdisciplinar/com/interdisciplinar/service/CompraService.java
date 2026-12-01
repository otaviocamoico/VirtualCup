
package interdisciplinar.com.interdisciplinar.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import interdisciplinar.com.interdisciplinar.entity.Compra;
import interdisciplinar.com.interdisciplinar.entity.Ingresso;
import interdisciplinar.com.interdisciplinar.entity.Usuario;
import interdisciplinar.com.interdisciplinar.repository.CompraRepository;

@Service
public class CompraService {

    private final CompraRepository compraRepository;
    private final IngressoService ingressoService;

    public CompraService(
            CompraRepository compraRepository,
            IngressoService ingressoService) {

        this.compraRepository = compraRepository;
        this.ingressoService = ingressoService;
    }

    // =========================================
    // SALVAR COMPRA
    // =========================================

    public Compra save(Compra compra) {
        return compraRepository.save(compra);
    }

    // =========================================
    // LISTAR TODAS AS COMPRAS
    // =========================================

    public List<Compra> findAll() {
        return compraRepository.findAll();
    }

    // =========================================
    // LISTAR COMPRAS DE UM USUÁRIO
    // =========================================

    public List<Compra> findByUsuarioId(Integer idUsuario) {
        return compraRepository.findByUsuario_IdUsuario(idUsuario);
    }

    // =========================================
    // OBTER PREÇO POR CATEGORIA
    // =========================================

    private BigDecimal obterPrecoPorCategoria(String categoria) {

        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException(
                "Selecione uma categoria para o ingresso."
            );
        }

        String categoriaNormalizada = categoria.trim()
                .toUpperCase(Locale.ROOT);

        switch (categoriaNormalizada) {

            case "INTEIRA":
                return new BigDecimal("120.00");

            case "MEIA-ENTRADA":
            case "MEIA ENTRADA":
                return new BigDecimal("60.00");

            case "VIP":
                return new BigDecimal("300.00");

            default:
                throw new IllegalArgumentException(
                    "Categoria de ingresso inválida."
                );
        }
    }

    // =========================================
    // REGISTRAR COMPRA SIMULADA
    // =========================================

    @Transactional
    public Compra registrarCompra(
            Compra compra,
            List<Ingresso> ingressos,
            Usuario usuario) {

        if (usuario == null || usuario.getIdUsuario() == null) {
            throw new IllegalArgumentException(
                "Não foi possível identificar o usuário da compra."
            );
        }

        if (ingressos == null || ingressos.isEmpty()) {
            throw new IllegalArgumentException(
                "Selecione pelo menos um ingresso para continuar."
            );
        }

        BigDecimal valorTotal = BigDecimal.ZERO;

        Integer idPartida = null;

        // =========================================
        // VALIDAR INGRESSOS E CALCULAR PREÇOS
        // =========================================

        for (Ingresso ingresso : ingressos) {

            if (ingresso.getPartida() == null
                    || ingresso.getPartida().getIdPartida() == null) {

                throw new IllegalArgumentException(
                    "Todos os ingressos devem estar associados a uma partida."
                );
            }

            // Todos os ingressos desta compra devem pertencer
            // à mesma partida selecionada.
            Integer idPartidaAtual =
                    ingresso.getPartida().getIdPartida();

            if (idPartida == null) {

                idPartida = idPartidaAtual;

            } else if (!idPartida.equals(idPartidaAtual)) {

                throw new IllegalArgumentException(
                    "Todos os ingressos de uma compra devem pertencer à mesma partida."
                );
            }

            if (ingresso.getSetorIngresso() == null
                    || ingresso.getSetorIngresso().isBlank()) {

                throw new IllegalArgumentException(
                    "Informe o setor de cada ingresso."
                );
            }

            if (ingresso.getAssentoIngresso() == null
                    || ingresso.getAssentoIngresso().isBlank()) {

                throw new IllegalArgumentException(
                    "Informe o assento de cada ingresso."
                );
            }

            // O preço é definido pelo servidor, nunca pelo formulário.
            String categoria = ingresso.getCategoriaIngresso();

            BigDecimal preco = obterPrecoPorCategoria(categoria);

            // Padroniza o nome da categoria
            ingresso.setCategoriaIngresso(
                categoria.trim().equalsIgnoreCase("VIP")
                    ? "VIP"
                    : categoria.trim().equalsIgnoreCase("INTEIRA")
                        ? "Inteira"
                        : "Meia-entrada"
            );

            ingresso.setPrecoIngresso(preco);

            valorTotal = valorTotal.add(preco);
        }

        // =========================================
        // PREENCHER DADOS DA COMPRA
        // =========================================

        compra.setDhCompra(LocalDateTime.now());

        compra.setVtCompra(valorTotal);

        compra.setStatusCompra("CONFIRMADA");

        compra.setMetodoCompra("SIMULADO");

        // Associação com o usuário autenticado
        compra.setUsuario(usuario);

        // Salva a compra para obter seu identificador
        Compra compraSalva = compraRepository.save(compra);

        // =========================================
        // PREENCHER DADOS DOS INGRESSOS
        // =========================================

        for (Ingresso ingresso : ingressos) {

            ingresso.setCodigoIngresso(
                UUID.randomUUID().toString()
            );

            ingresso.setStatusIngresso("EMITIDO");

            ingresso.setCompra(compraSalva);
        }

        // Salva todos os ingressos associados à compra
        ingressoService.saveAll(ingressos);

        return compraSalva;
    }

}
