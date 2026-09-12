package br.com.confeitaria.controller;

import br.com.confeitaria.dto.LoginRequest;
import br.com.confeitaria.service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final TokenService tokenService;

    @Value("${app.auth.username}")
    private String usuarioEsperado;

    @Value("${app.auth.password}")
    private String senhaEsperada;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest requisicao) {

        boolean usuarioValido = usuarioEsperado.equals(requisicao.usuario());
        boolean senhaValida = senhaEsperada.equals(requisicao.senha());

        if (!usuarioValido || !senhaValida) {
            return ResponseEntity.status(401)
                    .body(Map.of("erro", "Usuário ou senha inválidos"));
        }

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
}
