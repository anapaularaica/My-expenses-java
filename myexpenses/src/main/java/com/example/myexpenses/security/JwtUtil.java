package com.example.myexpenses.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.example.myexpenses.domain.model.Usuario;
import com.example.myexpenses.dto.usuario.LoginResponseDto;
import com.example.myexpenses.dto.usuario.UsuarioResponseDto;
import com.google.gson.Gson;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtUtil {

    @Value("${auth.jwt.secret}")
    private String jwtSecret;

    @Value("${auth.jwt-expiration-milliseg}")
    private Long jwtExpirationMillis;

    public String gerarToken(Authentication authentication) {
        Date agora = new Date();
        Date dataExpiracao = new Date(agora.getTime() + jwtExpirationMillis);
        Usuario usuario = (Usuario) authentication.getPrincipal();

        try {
            // precisa ter >= 32 bytes para HS256
            Key secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

            return Jwts.builder()
                    .setSubject(usuario.getUsername()) // API 0.11.5
                    .setIssuedAt(agora)
                    .setExpiration(dataExpiracao)
                    .signWith(secretKey, SignatureAlgorithm.HS256)
                    .compact();

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private Claims getClaims(String token) {
        try {
            Key secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

            return Jwts.parserBuilder()
                    .setSigningKey(secretKey) // API 0.11.5
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getUserName(String token) {
        Claims claims = getClaims(token);
        return (claims != null) ? claims.getSubject() : null;
    }

    public boolean isValidToken(String token) {
        Claims claims = getClaims(token);

        if (claims == null) {
            return false;
        }

        String email = claims.getSubject();
        Date dataExpiracao = claims.getExpiration();
        Date agora = new Date();

        return email != null && dataExpiracao != null && agora.before(dataExpiracao);
    }

    protected void writeAuthenticationResponse(HttpServletResponse response,
        String token,
        UsuarioResponseDto usuarioResponse) throws IOException {
        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setToken("Bearer " + token);
        loginResponseDto.setUsuario(usuarioResponse);

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(loginResponseDto));
    }
}
