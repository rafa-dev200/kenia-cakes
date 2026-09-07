package br.com.confeitaria.service;

import br.com.confeitaria.model.Produto;
import br.com.confeitaria.model.SaborProduto;
import br.com.confeitaria.repository.ProdutoRepository;
import br.com.confeitaria.repository.SaborProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SaborProdutoService {

    private final SaborProdutoRepository saborProdutoRepository;
    private final ProdutoRepository produtoRepository;

    public SaborProdutoService(
            SaborProdutoRepository saborProdutoRepository,
            ProdutoRepository produtoRepository
    ) {
        this.saborProdutoRepository = saborProdutoRepository;
        this.produtoRepository = produtoRepository;
    }

    public SaborProduto salvar(SaborProduto saborProduto) {

        Long produtoId = saborProduto.getProduto().getId();

        Produto produto = produtoRepository
                .findById(produtoId)
                .orElse(null);

        if (produto == null) {
            return null;
        }

        saborProduto.setProduto(produto);

        return saborProdutoRepository.save(saborProduto);
    }

    public List<SaborProduto> listarTodos() {
        return saborProdutoRepository.findAll();
    }

    public SaborProduto buscarPorId(Long id) {
        return saborProdutoRepository.findById(id).orElse(null);
    }

    public SaborProduto atualizar(Long id, SaborProduto saborAtualizado) {

        SaborProduto sabor = buscarPorId(id);

        if (sabor == null) {
            return null;
        }

        Long produtoId = saborAtualizado.getProduto().getId();

        Produto produto = produtoRepository
                .findById(produtoId)
                .orElse(null);

        if (produto == null) {
            return null;
        }

        sabor.setNome(saborAtualizado.getNome());
        sabor.setPrecoVenda(saborAtualizado.getPrecoVenda());
        sabor.setProduto(produto);

        return saborProdutoRepository.save(sabor);
    }

    public void excluir(Long id) {
        saborProdutoRepository.deleteById(id);
    }
}