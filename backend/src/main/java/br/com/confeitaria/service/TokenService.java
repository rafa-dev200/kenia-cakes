package br.com.confeitaria.service;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Guarda os tokens de sessão válidos em memória.
// Como só existe um usuário fixo (sem tabela no banco), não precisa de nada mais elaborado:
// ao reiniciar o backend, todo mundo precisa logar de novo, o que é aceitável para este caso.
// Cada token vale por 8 horas (um dia de trabalho). Depois disso é preciso logar de novo.
@Service
public class TokenService {

    static final Duration VALIDADE_TOKEN = Duration.ofHours(8);

    private final Map<String, Instant> tokensValidos = new ConcurrentHashMap<>();
    private final Clock relogio;

    public TokenService() {
        this(Clock.systemUTC());
    }

    // Construtor usado nos testes, para simular a passagem do tempo
    TokenService(Clock relogio) {
        this.relogio = relogio;
    }

    public String gerarToken() {
        removerExpirados();

        String token = UUID.randomUUID().toString();
        tokensValidos.put(token, relogio.instant().plus(VALIDADE_TOKEN));
        return token;
    }

    public boolean tokenValido(String token) {
        if (token == null) {
            return false;
        }

        Instant expiraEm = tokensValidos.get(token);

        if (expiraEm == null) {
            return false;
        }

        if (relogio.instant().isBefore(expiraEm)) {
            return true;
        }

        tokensValidos.remove(token);
        return false;
    }

    public void removerToken(String token) {
        if (token != null) {
            tokensValidos.remove(token);
        }
    }

    // Evita que tokens vencidos fiquem acumulando na memória
    private void removerExpirados() {
        Instant agora = relogio.instant();
        tokensValidos.values().removeIf(expiraEm -> !agora.isBefore(expiraEm));
    }
}
