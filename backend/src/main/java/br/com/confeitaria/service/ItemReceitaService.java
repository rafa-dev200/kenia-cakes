package br.com.confeitaria.service;

import br.com.confeitaria.model.Ingrediente;
import br.com.confeitaria.model.ItemReceita;
import br.com.confeitaria.model.Receita;
import br.com.confeitaria.repository.IngredienteRepository;
import br.com.confeitaria.repository.ItemReceitaRepository;
import br.com.confeitaria.repository.ReceitaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemReceitaService {

    private final ItemReceitaRepository itemReceitaRepository;
    private final ReceitaRepository receitaRepository;
    private final IngredienteRepository ingredienteRepository;

    public ItemReceitaService(
            ItemReceitaRepository itemReceitaRepository,
            ReceitaRepository receitaRepository,
            IngredienteRepository ingredienteRepository
    ) {
        this.itemReceitaRepository = itemReceitaRepository;
        this.receitaRepository = receitaRepository;
        this.ingredienteRepository = ingredienteRepository;
    }

    public ItemReceita salvar(ItemReceita itemReceita) {

        Long receitaId = itemReceita.getReceita().getId();
        Long ingredienteId = itemReceita.getIngrediente().getId();

        Receita receita = receitaRepository
                .findById(receitaId)
                .orElse(null);

        Ingrediente ingrediente = ingredienteRepository
                .findById(ingredienteId)
                .orElse(null);

        if (receita == null || ingrediente == null) {
            return null;
        }

        itemReceita.setReceita(receita);
        itemReceita.setIngrediente(ingrediente);

        return itemReceitaRepository.save(itemReceita);
    }

    public List<ItemReceita> listarTodos() {
        return itemReceitaRepository.findAll();
    }

    public ItemReceita buscarPorId(Long id) {
        return itemReceitaRepository.findById(id).orElse(null);
    }

    public void excluir(Long id) {
        itemReceitaRepository.deleteById(id);
    }
}