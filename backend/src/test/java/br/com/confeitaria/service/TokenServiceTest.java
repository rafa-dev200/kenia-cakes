package br.com.confeitaria.service;

import br.com.confeitaria.service.TentativaLoginServiceTest.RelogioDeTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private RelogioDeTeste relogio;
    private TokenService service;

    @BeforeEach
    void preparar() {
        relogio = new RelogioDeTeste(Instant.parse("2026-12-12T08:00:00Z"));
        service = new TokenService(relogio);
    }

    @Test
    void tokenNovoEhValido() {
        String token = service.gerarToken();

        assertTrue(service.tokenValido(token));
    }

    @Test
    void tokenContinuaValidoAntesDe8Horas() {
        String token = service.gerarToken();

        relogio.avancar(Duration.ofHours(7).plusMinutes(59));

        assertTrue(service.tokenValido(token));
    }

    @Test
    void tokenExpiraDepoisDe8Horas() {
        String token = service.gerarToken();

        relogio.avancar(Duration.ofHours(8));

        assertFalse(service.tokenValido(token));
    }

    @Test
    void tokenRemovidoNoLogoutDeixaDeValer() {
        String token = service.gerarToken();

        service.removerToken(token);

        assertFalse(service.tokenValido(token));
    }

    @Test
    void tokenNuloOuInventadoNaoEhValido() {
        assertFalse(service.tokenValido(null));
        assertFalse(service.tokenValido("token-que-nao-existe"));
    }

    @Test
    void cadaLoginGeraUmTokenDiferente() {
        assertNotEquals(service.gerarToken(), service.gerarToken());
    }
}
