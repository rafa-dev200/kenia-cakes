package br.com.confeitaria.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class TentativaLoginServiceTest {

    private RelogioDeTeste relogio;
    private TentativaLoginService service;

    @BeforeEach
    void preparar() {
        relogio = new RelogioDeTeste(Instant.parse("2026-12-12T10:00:00Z"));
        service = new TentativaLoginService(relogio);
    }

    @Test
    void naoBloqueiaAntesDaQuintaFalha() {
        for (int i = 0; i < 4; i++) {
            service.registrarFalha("dandara");
        }

        assertFalse(service.estaBloqueado("dandara"));
    }

    @Test
    void bloqueiaNaQuintaFalha() {
        errarSenha("dandara", 5);

        assertTrue(service.estaBloqueado("dandara"));
        assertEquals(15, service.minutosRestantes("dandara"));
    }

    @Test
    void desbloqueiaDepoisDe15Minutos() {
        errarSenha("dandara", 5);

        relogio.avancar(Duration.ofMinutes(14));
        assertTrue(service.estaBloqueado("dandara"));

        relogio.avancar(Duration.ofMinutes(1));
        assertFalse(service.estaBloqueado("dandara"));
    }

    @Test
    void depoisDoBloqueioOContadorRecomeca() {
        errarSenha("dandara", 5);
        relogio.avancar(Duration.ofMinutes(15));
        assertFalse(service.estaBloqueado("dandara"));

        service.registrarFalha("dandara");

        assertFalse(service.estaBloqueado("dandara"));
    }

    @Test
    void loginCertoZeraAsFalhas() {
        errarSenha("dandara", 4);
        service.registrarSucesso("dandara");
        service.registrarFalha("dandara");

        assertFalse(service.estaBloqueado("dandara"));
    }

    @Test
    void ignoraMaiusculasEEspacosNoUsuario() {
        errarSenha("Dandara ", 5);

        assertTrue(service.estaBloqueado("dandara"));
    }

    @Test
    void bloqueioDeUmUsuarioNaoAfetaOutro() {
        errarSenha("dandara", 5);

        assertFalse(service.estaBloqueado("outro"));
    }

    @Test
    void aceitaUsuarioNuloSemErro() {
        errarSenha(null, 5);

        assertTrue(service.estaBloqueado(null));
    }

    private void errarSenha(String usuario, int vezes) {
        for (int i = 0; i < vezes; i++) {
            service.registrarFalha(usuario);
        }
    }

    // Relógio que só anda quando o teste manda, para não precisar esperar de verdade
    static class RelogioDeTeste extends Clock {
        private Instant agora;

        RelogioDeTeste(Instant inicio) {
            this.agora = inicio;
        }

        void avancar(Duration tempo) {
            agora = agora.plus(tempo);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
