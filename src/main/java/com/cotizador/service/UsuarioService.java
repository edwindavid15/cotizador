package com.cotizador.service;

import com.cotizador.dto.PerfilForm;
import com.cotizador.dto.RegistroForm;
import com.cotizador.model.Usuario;
import com.cotizador.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = repo.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(u.getEmail()).password(u.getPassword()).roles("PROFESIONAL").build();
    }

    public boolean existeEmail(String email) {
        return repo.existsByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public Usuario registrar(RegistroForm f) {
        Usuario u = new Usuario();
        u.setNombre(f.getNombre().trim());
        u.setProfesion(limpiar(f.getProfesion()));
        u.setEmail(f.getEmail().trim().toLowerCase());
        u.setPassword(encoder.encode(f.getPassword()));
        return repo.save(u);
    }

    public Usuario porEmail(String email) {
        return repo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Transactional
    public void actualizarPerfil(Usuario u, PerfilForm f) {
        u.setNombre(f.getNombre().trim());
        u.setProfesion(limpiar(f.getProfesion()));
        u.setDocumento(limpiar(f.getDocumento()));
        u.setTelefono(limpiar(f.getTelefono()));
        u.setDireccion(limpiar(f.getDireccion()));
        u.setCiudad(limpiar(f.getCiudad()));
        repo.save(u);
    }

    public PerfilForm aFormulario(Usuario u) {
        PerfilForm f = new PerfilForm();
        f.setNombre(u.getNombre());
        f.setProfesion(u.getProfesion());
        f.setDocumento(u.getDocumento());
        f.setTelefono(u.getTelefono());
        f.setDireccion(u.getDireccion());
        f.setCiudad(u.getCiudad());
        return f;
    }

    static String limpiar(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
