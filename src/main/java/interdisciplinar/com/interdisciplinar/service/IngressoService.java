
package interdisciplinar.com.interdisciplinar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import interdisciplinar.com.interdisciplinar.entity.Ingresso;
import interdisciplinar.com.interdisciplinar.repository.IngressoRepository;

@Service
public class IngressoService {

    private final IngressoRepository ingressoRepository;

    public IngressoService(IngressoRepository ingressoRepository) {
        this.ingressoRepository = ingressoRepository;
    }

    // =========================================
    // SALVAR INGRESSO
    // =========================================

    public Ingresso save(Ingresso ingresso) {
        return ingressoRepository.save(ingresso);
    }

    // =========================================
    // SALVAR VÁRIOS INGRESSOS
    // =========================================

    public List<Ingresso> saveAll(List<Ingresso> ingressos) {
        return ingressoRepository.saveAll(ingressos);
    }

    // =========================================
    // LISTAR TODOS OS INGRESSOS
    // =========================================

    public List<Ingresso> findAll() {
        return ingressoRepository.findAll();
    }

    // =========================================
    // LISTAR INGRESSOS DE UMA COMPRA
    // =========================================

    public List<Ingresso> findByCompraId(Integer idCompra) {
        return ingressoRepository.findByCompra_IdCompra(idCompra);
    }

}
