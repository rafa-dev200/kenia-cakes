package br.com.confeitaria.controller;

import br.com.confeitaria.dto.LoginRequest;
import br.com.confeitaria.service.TentativaLoginService;
import br.com.confeitaria.service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final TokenService tokenService;
    private final TentativaLoginService tentativaLoginService;

    @Value("${app.auth.username}")
    private String usuarioEsperado;

    @Value("${app.auth.password}")
    private String senhaEsperada;

    public AuthController(TokenService tokenService, TentativaLoginService tentativaLoginService) {
        this.tokenService = tokenService;
        this.tentativaLoginService = tentativaLoginService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest requisicao) {

        String usuario = requisicao.usuario();

        // Se já errou a senha muitas vezes, nem confere: responde que está bloqueado
        if (tentativaLoginService.estaBloqueado(usuario)) {
            long minutos = tentativaLoginService.minutosRestantes(usuario);
            return ResponseEntity.status(429)
                    .body(Map.of("erro", "Muitas tentativas erradas. Tente de novo em " + minutos + " minuto(s)."));
        }

        // Confere usuário e senha sempre os dois, para a resposta não indicar qual deles está errado
        boolean usuarioValido = iguais(usuarioEsperado, usuario);
        boolean senhaValida = iguais(senhaEsperada, requisicao.senha());

        if (!usuarioValido || !senhaValida) {
            tentativaLoginService.registrarFalha(usuario);
            return ResponseEntity.status(401)
                    .body(Map.of("erro", "Usuário ou senha inválidos"));
        }

        tentativaLoginService.registrarSucesso(usuario);
        String token = tokenService.gerarToken();

        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String cabecalhoAutorizacao
    ) {
        if (cabecalhoAutorizacao != null && cabecalhoAutorizacao.startsWith("Bearer ")) {
            tokenService.removerToken(cabecalhoAutorizacao.substring(7));
        }

        return ResponseEntity.noContent().build();
    }

    // Compara em tempo constante (MessageDigest.isEqual) em vez de usar equals,
    // assim o tempo de resposta não dá pista de quantos caracteres da senha estão certos.
    private boolean iguais(String esperado, String informado) {
        if (esperado == null || informado == null) {
            return false;
        }

        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                informado.getBytes(StandardCharsets.UTF_8)
        );
    }
}
