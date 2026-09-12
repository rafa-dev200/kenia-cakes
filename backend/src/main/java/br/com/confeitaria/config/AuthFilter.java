package br.com.confeitaria.config;

import br.com.confeitaria.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

// Exige um token válido (Authorization: Bearer ...) em toda rota, exceto /auth/**.
// Esse filtro roda ANTES do processamento de CORS do Spring MVC, então quando ele
// bloqueia uma requisição precisa adicionar o cabeçalho Access-Control-Allow-Origin
// manualmente — senão o navegador trata a resposta 401 como erro de CORS em vez de
// deixar o frontend ler o status real.
@Component
public class AuthFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    @Value("${app.cors.allowed-origins}")
    private String origensPermitidas;

    public AuthFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String caminho = request.getRequestURI();

        boolean rotaLivre = "OPTIONS".equalsIgnoreCase(request.getMethod())
                || caminho.startsWith("/auth/");

        if (rotaLivre) {
            filterChain.doFilter(request, response);
            return;
        }

        String cabecalhoAutorizacao = request.getHeader("Authorization");
        String token = null;

        if (cabecalhoAutorizacao != null && cabecalhoAutorizacao.startsWith("Bearer ")) {
            token = cabecalhoAutorizacao.substring(7);
        }

        if (tokenService.tokenValido(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        adicionarCabecalhoCors(request, response);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"erro\":\"Não autenticado\"}");
    }

    private void adicionarCabecalhoCors(HttpServletRequest request, HttpServletResponse response) {

        String origem = request.getHeader("Origin");

        if (origem == null) {
            return;
        }

        List<String> permitidas = Arrays.asList(origensPermitidas.split(","));

        if (permitidas.contains(origem)) {
            response.setHeader("Access-Control-Allow-Origin", origem);
        }
    }
}
