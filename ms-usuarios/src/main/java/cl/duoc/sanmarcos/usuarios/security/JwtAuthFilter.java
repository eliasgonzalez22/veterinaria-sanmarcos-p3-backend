package cl.duoc.sanmarcos.usuarios.security;

import cl.duoc.sanmarcos.usuarios.model.Usuario;
import cl.duoc.sanmarcos.usuarios.repository.UsuarioRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtAuthFilter extends OncePerRequestFilter {
    public static final String ATRIBUTO_ERROR = "jwt_error";

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String encabezado = request.getHeader("Authorization");
        if (encabezado != null && encabezado.startsWith("Bearer ")) {
            String token = encabezado.substring(7);
            try {
                UsuarioAutenticado delToken = jwtService.validar(token);
                Optional<Usuario> enBase = usuarioRepository.findById(delToken.id());
                if (enBase.isEmpty() || !enBase.get().isActivo()) {
                    request.setAttribute(ATRIBUTO_ERROR, "La cuenta no existe o fue desactivada");
                } else {
                    Usuario usuario = enBase.get();
                    String rolActual = usuario.getRol().getNombre();
                    UsuarioAutenticado actual = new UsuarioAutenticado(usuario.getId(), usuario.getEmail(), rolActual);
                    var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + rolActual));
                    var autenticacion = new UsernamePasswordAuthenticationToken(actual, null, autoridades);
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                }
            } catch (ExpiredJwtException e) {
                request.setAttribute(ATRIBUTO_ERROR, "El token vencio, inicia sesion nuevamente");
            } catch (JwtException | IllegalArgumentException e) {
                request.setAttribute(ATRIBUTO_ERROR, "Token invalido o alterado");
            }
        }
        chain.doFilter(request, response);
    }
}
