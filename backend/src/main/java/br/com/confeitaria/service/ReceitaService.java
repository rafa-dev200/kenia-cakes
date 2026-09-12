package br.com.confeitaria.service;

import br.com.confeitaria.model.ItemReceita;
import br.com.confeitaria.model.Receita;
import br.com.confeitaria.repository.ReceitaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;

    public ReceitaService(ReceitaRepository receitaRepository) {
        this.receitaRepository = receitaRepository;
    }

    public Receita salvar(Receita receita) {

        // Conecta cada item à receita antes de salvar.
        // O relacionamento @ManyToOne dentro de ItemReceita não se preenche sozinho,
        // então precisamos fazer isso manualmente em código Java.
        for (ItemReceita item : receita.getItens()) {
            item.setReceita(receita);
        }

        return receitaRepository.save(receita);
    }

    public List<Receita> listarTodos() {
        return receitaRepository.findAll();
    }

    public Receita buscarPorId(Long id) {
        return receitaRepository.findById(id).orElse(null);
    }

    public Receita atualizar(Long id, Receita receitaAtualizada) {

        Receita receita = buscarPorId(id);

        if (receita == null) {
            return null;
        }

        receita.setNome(receitaAtualizada.getNome());
        receita.setRendimento(receitaAtualizada.getRendimento());
        receita.setMargemLucro(receitaAtualizada.getMargemLucro());
        receita.setPrecoVenda(receitaAtualizada.getPrecoVenda());
        receita.setSabor(receitaAtualizada.getSabor());

        // Substitui a lista de itens antiga pela nova.
        // Importante: limpamos a lista existente (em vez de trocar a referência)
        // para o orphanRemoval conseguir apagar do banco os itens que foram removidos.
        receita.getItens().clear();

        for (ItemReceita item : receitaAtualizada.getItens()) {
            item.setReceita(receita);
            receita.getItens().add(item);
        }

        return receitaRepository.save(receita);
    }

    public void excluir(Long id) {
        receitaRepository.deleteById(id);
    }
}