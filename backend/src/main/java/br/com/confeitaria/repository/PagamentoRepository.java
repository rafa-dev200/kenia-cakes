package br.com.confeitaria.repository;

import br.com.confeitaria.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByVendaId(Long vendaId);
}