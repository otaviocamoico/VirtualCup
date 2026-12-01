
package interdisciplinar.com.interdisciplinar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import interdisciplinar.com.interdisciplinar.entity.Compra;

public interface CompraRepository extends JpaRepository<Compra, Integer> {

    // =========================================
    // LISTAR COMPRAS DE UM USUÁRIO
    // =========================================

    List<Compra> findByUsuario_IdUsuario(Integer idUsuario);

}
