package com.project.mostrador_api.service;

import com.project.mostrador_api.dto.authDTO.AuthRequestDTO;
import com.project.mostrador_api.dto.authDTO.AuthResponseDTO;
import com.project.mostrador_api.entity.Usuario;
import com.project.mostrador_api.enums.EstadoTienda;
import com.project.mostrador_api.repository.UsuarioRepository;
import com.project.mostrador_api.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService)
    {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(AuthRequestDTO request)
    {
        String codigoTienda = request.getCodigoTienda().trim().toUpperCase();
        String username = request.getUsername().trim().toLowerCase();

        Usuario usuario = usuarioRepository
                .findActivoByCodigoTiendaAndUsername(codigoTienda, username)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas o tienda incorrecta"));

        if (usuario.getTienda().getEstado() == EstadoTienda.SUSPENDIDA)
            throw new BadCredentialsException("La tienda se encuentra suspendida");

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword()))
            throw new BadCredentialsException("Credenciales inválidas o tienda incorrecta");

        String token = jwtService.generateToken(usuario.getUsername(), usuario.getTienda().getId());

        return AuthResponseDTO.builder().token(token).build();
    }
}
