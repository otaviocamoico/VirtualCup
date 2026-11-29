
package interdisciplinar.com.interdisciplinar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import interdisciplinar.com.interdisciplinar.entity.Partida;

public interface PartidaRepository extends JpaRepository<Partida, Integer> {

    // Verificar se existe partida vinculada ao estádio
    boolean existsByEstadio_IdEstadio(Integer idEstadio);

    // Verificar se a seleção aparece como Seleção A
    boolean existsBySelecaoA_IdSelecao(Integer idSelecao);

    // Verificar se a seleção aparece como Seleção B
    boolean existsBySelecaoB_IdSelecao(Integer idSelecao);

}
