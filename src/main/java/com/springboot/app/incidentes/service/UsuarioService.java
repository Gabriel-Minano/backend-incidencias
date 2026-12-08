package com.springboot.app.incidentes.service;

import com.springboot.app.incidentes.dto.request.UsuarioRequest;
import com.springboot.app.incidentes.dto.request.UsuarioUpdateRequest;
import com.springboot.app.incidentes.dto.response.UsuarioResponse;
import com.springboot.app.incidentes.exception.BusinessException;
import com.springboot.app.incidentes.exception.DuplicateResourceException;
import com.springboot.app.incidentes.exception.ResourceNotFoundException;
import com.springboot.app.incidentes.model.Rol;
import com.springboot.app.incidentes.model.Usuario;
import com.springboot.app.incidentes.repository.RolRepository;
import com.springboot.app.incidentes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    private final RolRepository rolRepository;

    private final PasswordEncoder passwordEncoder;

    public Page<UsuarioResponse> listarUsuarios(Pageable pageable) {
        return usuarioRepository.findAll(pageable).map(this::toResponse);
    }

    public UsuarioResponse obtenerPorId(Integer id) {
        return toResponse(buscarUsuarioPorId(id));
    }

    public Usuario buscarUsuarioPorId(Integer id) {
        return usuarioRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuario no encontrado con el id: " + id)
        );
    }

    @Transactional
    public UsuarioResponse crearUsuario(UsuarioRequest request) {
        bloquearAdministracion();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setPassword(codificarPassword(request.password()));
        usuario.setRoles(buscarRoles(request.roles()));
        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(Integer id, UsuarioUpdateRequest request) {
        bloquearAdministracion();
        Usuario usuario = buscarUsuarioPorId(id);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("El correo ya está registrado");
        }

        Set<Rol> roles = buscarRoles(request.roles());
        if (!tieneRolAdmin(roles)) {
            validarUltimoAdministrador(usuario);
        }

        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setRoles(roles);
        if (request.password() != null) {
            usuario.setPassword(codificarPassword(request.password()));
        }
        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void desactivarUsuario(Integer id) {
        bloquearAdministracion();
        Usuario usuario = buscarUsuarioPorId(id);
        validarUltimoAdministrador(usuario);
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioResponse reactivarUsuario(Integer id) {
        bloquearAdministracion();
        Usuario usuario = buscarUsuarioPorId(id);
        usuario.setActivo(true);
        return toResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        Set<String> roles = new TreeSet<>();
        for (Rol rol : usuario.getRoles()) {
            roles.add(rol.getNombre());
        }
        return new UsuarioResponse(
                usuario.getId(), usuario.getNombre(), usuario.getApellido(),
                usuario.getEmail(), usuario.getActivo(), roles
        );
    }

    private Set<Rol> buscarRoles(Set<String> nombres) {
        Set<Rol> roles = new HashSet<>();
        for (String nombre : nombres) {
            if (!Set.of("ROLE_ADMIN", "ROLE_TECNICO").contains(nombre)) {
                throw new BusinessException("Rol no permitido: " + nombre);
            }
            roles.add(rolRepository.findByNombre(nombre).orElseThrow(
                    () -> new BusinessException("Rol no configurado: " + nombre)
            ));
        }
        return roles;
    }

    private String codificarPassword(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("La contraseña no puede superar 72 bytes UTF-8");
        }
        return passwordEncoder.encode(password);
    }

    private void bloquearAdministracion() {
        // Serializa los cambios de cuentas para conservar al menos un administrador activo.
        rolRepository.buscarParaActualizar("ROLE_ADMIN").orElseThrow(
                () -> new BusinessException("El rol de administrador no está configurado")
        );
    }

    private void validarUltimoAdministrador(Usuario usuario) {
        if (Boolean.TRUE.equals(usuario.getActivo()) && tieneRolAdmin(usuario.getRoles())
                && usuarioRepository.countByActivoTrueAndRoles_Nombre("ROLE_ADMIN") <= 1) {
            throw new BusinessException("No se puede desactivar ni quitar el rol al último administrador activo");
        }
    }

    private boolean tieneRolAdmin(Set<Rol> roles) {
        for (Rol rol : roles) {
            if ("ROLE_ADMIN".equals(rol.getNombre())) {
                return true;
            }
        }
        return false;
    }

}
