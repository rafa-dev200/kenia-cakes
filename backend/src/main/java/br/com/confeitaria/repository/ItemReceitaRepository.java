package br.com.confeitaria.repository;

import br.com.confeitaria.model.ItemReceita;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemReceitaRepository extends JpaRepository<ItemReceita, Long> {

}