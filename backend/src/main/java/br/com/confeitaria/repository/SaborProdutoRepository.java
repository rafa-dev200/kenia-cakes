package br.com.confeitaria.repository;

import br.com.confeitaria.model.SaborProduto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaborProdutoRepository extends JpaRepository<SaborProduto, Long> {

}