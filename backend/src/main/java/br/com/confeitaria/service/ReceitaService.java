package br.com.confeitaria.service;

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

        return receitaRepository.save(receita);
    }

    public void excluir(Long id) {
        receitaRepository.deleteById(id);
    }
}