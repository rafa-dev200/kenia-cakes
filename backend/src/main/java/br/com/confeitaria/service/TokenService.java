package br.com.confeitaria.service;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Guarda os tokens de sessão válidos em memória.
// Como só existe um usuário fixo (sem tabela no banco), não precisa de nada mais elaborado:
// ao reiniciar o backend, todo mundo precisa logar de novo, o que é aceitável para este caso.
@Service
public class TokenService {

    private final Set<String> tokensValidos = ConcurrentHashMap.newKeySet();

    public String gerarToken() {
        String token = UUID.randomUUID().toString();
        tokensValidos.add(token);
        return token;
    }

    public boolean tokenValido(String token) {
        return token != null && tokensValidos.contains(token);
    }

    public void removerToken(String token) {
        tokensValidos.remove(token);
    }
}
