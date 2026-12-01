
package interdisciplinar.com.interdisciplinar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import interdisciplinar.com.interdisciplinar.entity.Ingresso;

public interface IngressoRepository extends JpaRepository<Ingresso, Integer> {

    // =========================================
    // LISTAR INGRESSOS DE UMA COMPRA
    // =========================================

    List<Ingresso> findByCompra_IdCompra(Integer idCompra);

}
