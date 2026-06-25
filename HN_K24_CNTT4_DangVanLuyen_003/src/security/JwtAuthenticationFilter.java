package com.rikkei.security;

import com.rikkei.security.exception.JwtAuthenticationException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {

                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();

                if (username != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    // TODO:
                    // Tạo Authentication
                    // SecurityContextHolder.getContext().setAuthentication(authentication);

                }

            } catch (SignatureException ex) {

                throw new JwtAuthenticationException(
                        "Invalid JWT signature", ex);

            } catch (ExpiredJwtException ex) {

                throw new JwtAuthenticationException(
                        "JWT token has expired", ex);

            } catch (MalformedJwtException ex) {

                throw new JwtAuthenticationException(
                        "Malformed JWT token", ex);

            } catch (UnsupportedJwtException ex) {

                throw new JwtAuthenticationException(
                        "Unsupported JWT token", ex);

            } catch (IllegalArgumentException ex) {

                throw new JwtAuthenticationException(
                        "JWT token is empty", ex);

            } catch (JwtException ex) {

                throw new JwtAuthenticationException(
                        "Invalid JWT token", ex);

            }
        }

        filterChain.doFilter(request, response);
    }
}