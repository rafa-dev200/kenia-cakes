package br.com.confeitaria.repository;

import br.com.confeitaria.model.Caixa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaixaRepository extends JpaRepository<Caixa, Long> {

    // As entradas geradas por pagamento têm a descrição "Pagamento da venda #id"
    List<Caixa> findByDescricao(String descricao);
}
