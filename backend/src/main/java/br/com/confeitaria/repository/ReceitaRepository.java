package br.com.confeitaria.repository;

import br.com.confeitaria.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    Optional<Receita> findBySabor_Id(Long saborId);

}