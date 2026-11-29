
package interdisciplinar.com.interdisciplinar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import interdisciplinar.com.interdisciplinar.entity.Selecao;
import interdisciplinar.com.interdisciplinar.repository.SelecaoRepository;

@Service
public class SelecaoService {

    private final SelecaoRepository selecaoRepository;
    private final PartidaService partidaService;

    public SelecaoService(
            SelecaoRepository selecaoRepository,
            PartidaService partidaService) {

        this.selecaoRepository = selecaoRepository;
        this.partidaService = partidaService;
    }

    // Cadastrar ou atualizar seleção
    public Selecao save(Selecao selecao) {
        return selecaoRepository.save(selecao);
    }

    // Listar todas as seleções
    public List<Selecao> findAll() {
        return selecaoRepository.findAll();
    }

    // Buscar seleção pelo ID
    public Optional<Selecao> findById(Integer id) {
        return selecaoRepository.findById(id);
    }

    // Verificar se a seleção existe
    public boolean existsById(Integer id) {
        return selecaoRepository.existsById(id);
    }

    // Excluir seleção
    public void deleteById(Integer id) {

        // Verificar se existem partidas vinculadas à seleção
        if (partidaService.existsBySelecaoId(id)) {

            throw new IllegalArgumentException(
                "Não é possível excluir esta seleção porque existem partidas vinculadas a ela."
            );
        }

        selecaoRepository.deleteById(id);
    }

}
