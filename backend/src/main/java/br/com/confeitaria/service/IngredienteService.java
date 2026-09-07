package br.com.confeitaria.service;

import br.com.confeitaria.model.Ingrediente;
import br.com.confeitaria.repository.IngredienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngredienteService {

    private final IngredienteRepository ingredienteRepository;

    public IngredienteService(IngredienteRepository ingredienteRepository) {
        this.ingredienteRepository = ingredienteRepository;
    }

    public Ingrediente salvar(Ingrediente ingrediente) {
        return ingredienteRepository.save(ingrediente);
    }

    public List<Ingrediente> listarTodos() {
        return ingredienteRepository.findAll();
    }

    public Ingrediente buscarPorId(Long id) {
        return ingredienteRepository.findById(id).orElse(null);
    }

    public Ingrediente atualizar(Long id, Ingrediente ingredienteAtualizado) {

        Ingrediente ingrediente = buscarPorId(id);

        if (ingrediente == null) {
            return null;
        }

        ingrediente.setNome(ingredienteAtualizado.getNome());
        ingrediente.setQuantidadeEmbalagem(
                ingredienteAtualizado.getQuantidadeEmbalagem()
        );
        ingrediente.setUnidade(ingredienteAtualizado.getUnidade());
        ingrediente.setPrecoEmbalagem(
                ingredienteAtualizado.getPrecoEmbalagem()
        );

        return ingredienteRepository.save(ingrediente);
    }

    public void excluir(Long id) {
        ingredienteRepository.deleteById(id);
    }
}