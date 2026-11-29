
package interdisciplinar.com.interdisciplinar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import interdisciplinar.com.interdisciplinar.entity.Partida;
import interdisciplinar.com.interdisciplinar.repository.PartidaRepository;

@Service
public class PartidaService {

    private final PartidaRepository partidaRepository;

    public PartidaService(PartidaRepository partidaRepository) {
        this.partidaRepository = partidaRepository;
    }

    // =========================================
    // CADASTRAR OU ATUALIZAR PARTIDA
    // =========================================

    public Partida save(Partida partida) {

        validarPartida(partida);

        return partidaRepository.save(partida);
    }

    // =========================================
    // LISTAR TODAS AS PARTIDAS
    // =========================================

    public List<Partida> findAll() {
        return partidaRepository.findAll();
    }

    // =========================================
    // BUSCAR PARTIDA PELO ID
    // =========================================

    public Optional<Partida> findById(Integer id) {
        return partidaRepository.findById(id);
    }

    // =========================================
    // VERIFICAR SE A PARTIDA EXISTE
    // =========================================

    public boolean existsById(Integer id) {
        return partidaRepository.existsById(id);
    }

    // =========================================
    // VERIFICAR VÍNCULO COM ESTÁDIO
    // =========================================

    public boolean existsByEstadioId(Integer idEstadio) {
        return partidaRepository.existsByEstadio_IdEstadio(idEstadio);
    }

    // =========================================
    // VERIFICAR VÍNCULO COM SELEÇÃO
    // =========================================

    public boolean existsBySelecaoId(Integer idSelecao) {

        return partidaRepository.existsBySelecaoA_IdSelecao(idSelecao)
                || partidaRepository.existsBySelecaoB_IdSelecao(idSelecao);
    }

    // =========================================
    // EXCLUIR PARTIDA
    // =========================================

    public void deleteById(Integer id) {
        partidaRepository.deleteById(id);
    }

    // =========================================
    // VALIDAR DADOS DA PARTIDA
    // =========================================

    private void validarPartida(Partida partida) {

        if (partida == null) {
            throw new IllegalArgumentException(
                "Os dados da partida não foram informados."
            );
        }

        if (partida.getDhPartida() == null) {
            throw new IllegalArgumentException(
                "A data e o horário da partida são obrigatórios."
            );
        }

        if (partida.getFasePartida() == null
                || partida.getFasePartida().isBlank()) {

            throw new IllegalArgumentException(
                "A fase da partida é obrigatória."
            );
        }

        if (partida.getGolsaPartida() == null
                || partida.getGolsaPartida() < 0) {

            throw new IllegalArgumentException(
                "O número de gols da seleção A deve ser igual ou maior que zero."
            );
        }

        if (partida.getGolsbPartida() == null
                || partida.getGolsbPartida() < 0) {

            throw new IllegalArgumentException(
                "O número de gols da seleção B deve ser igual ou maior que zero."
            );
        }

        if (partida.getEstadio() == null) {
            throw new IllegalArgumentException(
                "É obrigatório selecionar um estádio."
            );
        }

        if (partida.getSelecaoA() == null) {
            throw new IllegalArgumentException(
                "É obrigatório selecionar a seleção A."
            );
        }

        if (partida.getSelecaoB() == null) {
            throw new IllegalArgumentException(
                "É obrigatório selecionar a seleção B."
            );
        }

        // Verificar se as duas seleções são diferentes
        Integer idSelecaoA = partida.getSelecaoA().getIdSelecao();
        Integer idSelecaoB = partida.getSelecaoB().getIdSelecao();

        boolean mesmaSelecao =
            partida.getSelecaoA() == partida.getSelecaoB()
            || (idSelecaoA != null && idSelecaoA.equals(idSelecaoB));

        if (mesmaSelecao) {
            throw new IllegalArgumentException(
                "Uma seleção não pode disputar uma partida contra ela mesma."
            );
        }
    }

}
