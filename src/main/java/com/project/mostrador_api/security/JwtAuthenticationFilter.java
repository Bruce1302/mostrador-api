package com.project.mostrador_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter  extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService)
    {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException
    {
        try
        {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer "))
            {
                String token = authHeader.substring(7).trim();
                String username = jwtService.extractUsername(token);

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null && jwtService.isTokenValid(token, username))
                {
                    UUID tiendaId = jwtService.extractTiendaId(token);

                    if (tiendaId != null)
                        TenantContext.setCurrentTenant(tiendaId);

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username,null, Collections.emptyList());
                    authToken.setDetails( new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            filterChain.doFilter(request, response);
        }
        catch (Exception ex)
        {
            // Si el token es inválido o expiró, limpiamos contexto y dejamos que la cadena de seguridad responda 401/403 si la ruta es protegida
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);

        } finally {  TenantContext.clear(); }
    }
}
