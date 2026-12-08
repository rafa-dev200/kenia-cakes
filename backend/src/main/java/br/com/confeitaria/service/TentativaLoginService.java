package br.com.confeitaria.service;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Controla as tentativas de login erradas para dificultar ataques de força bruta.
// Depois de 5 senhas erradas seguidas, o usuário fica bloqueado por 15 minutos.
// Os dados ficam em memória, assim como os tokens: se o backend reiniciar, o contador zera.
@Service
public class TentativaLoginService {

    static final int MAXIMO_TENTATIVAS = 5;
    static final Duration TEMPO_BLOQUEIO = Duration.ofMinutes(15);

    private final Map<String, Tentativas> tentativasPorUsuario = new ConcurrentHashMap<>();
    private final Clock relogio;

    public TentativaLoginService() {
        this(Clock.systemUTC());
    }

    // Construtor usado nos testes, para controlar o horário sem precisar esperar 15 minutos
    TentativaLoginService(Clock relogio) {
        this.relogio = relogio;
    }

    public boolean estaBloqueado(String usuario) {
        Tentativas tentativas = tentativasPorUsuario.get(chave(usuario));

        if (tentativas == null || tentativas.bloqueadoAte == null) {
            return false;
        }

        if (relogio.instant().isBefore(tentativas.bloqueadoAte)) {
            return true;
        }

        // o tempo de bloqueio acabou, então começa a contar do zero de novo
        tentativasPorUsuario.remove(chave(usuario));
        return false;
    }

    public long minutosRestantes(String usuario) {
        Tentativas tentativas = tentativasPorUsuario.get(chave(usuario));

        if (tentativas == null || tentativas.bloqueadoAte == null) {
            return 0;
        }

        long segundos = Duration.between(relogio.instant(), tentativas.bloqueadoAte).getSeconds();
        return Math.max(1, (segundos + 59) / 60);
    }

    public void registrarFalha(String usuario) {
        Tentativas tentativas = tentativasPorUsuario.computeIfAbsent(chave(usuario), k -> new Tentativas());

        synchronized (tentativas) {
            tentativas.falhas++;

            if (tentativas.falhas >= MAXIMO_TENTATIVAS) {
                tentativas.bloqueadoAte = relogio.instant().plus(TEMPO_BLOQUEIO);
            }
        }
    }

    public void registrarSucesso(String usuario) {
        tentativasPorUsuario.remove(chave(usuario));
    }

    private String chave(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase();
    }

    private static class Tentativas {
        int falhas;
        Instant bloqueadoAte;
    }
}
