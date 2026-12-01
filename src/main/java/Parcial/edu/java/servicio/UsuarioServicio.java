package Parcial.edu.java.servicio;

import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import Parcial.edu.java.modelo.Usuario;
import Parcial.edu.java.repositorio.UsuarioRepositorio;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class UsuarioServicio implements IUsuarioServicio, UserDetailsService {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Usuario buscarPorLogin(String login) {
        return usuarioRepositorio.findByLogin(login).orElse(null);
    }

    @Override
    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepositorio.findByCorreo(correo).orElse(null);
    }

    @Override
    public List<Usuario> listar() {
        return usuarioRepositorio.findAll();
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        usuario.setClave(passwordEncoder.encode(usuario.getClave()));
        return usuarioRepositorio.save(usuario);
    }

    @Override
    public Usuario actualizar(Usuario usuario, String claveNueva) {
        if (claveNueva != null && !claveNueva.isEmpty()) {
            usuario.setClave(passwordEncoder.encode(claveNueva));
        }
        return usuarioRepositorio.save(usuario);
    }

    @Override
    public Usuario buscarId(Integer id) {
        return usuarioRepositorio.findById(id).orElse(null);
    }

    @Override
    public void eliminar(Integer id) {
        usuarioRepositorio.deleteById(id);
    }

    @Override
    public boolean cambiarContrasena(String login, String claveActual, String claveNueva) {
        Usuario usuario = buscarPorLogin(login);
        if (usuario == null) {
            return false;
        }
        if (!passwordEncoder.matches(claveActual, usuario.getClave())) {
            return false;
        }
        usuario.setClave(passwordEncoder.encode(claveNueva));
        usuarioRepositorio.save(usuario);
        return true;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepositorio.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        String autoridad = "ROLE_USER";
        if (usuario.getIdRol() != null && usuario.getIdRol().getNombre() != null) {
            String nombreRol = usuario.getIdRol().getNombre().trim().toUpperCase();
            autoridad = nombreRol.startsWith("ROLE_") ? nombreRol : "ROLE_" + nombreRol;
        }

        return new User(
                usuario.getLogin(),
                usuario.getClave(),
                Collections.singletonList(new SimpleGrantedAuthority(autoridad))
        );
    }
}