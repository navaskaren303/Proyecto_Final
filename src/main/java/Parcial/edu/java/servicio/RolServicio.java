package Parcial.edu.java.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import Parcial.edu.java.modelo.Rol;
import Parcial.edu.java.repositorio.RolRepositorio;
import Parcial.edu.java.repositorio.UsuarioRepositorio;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class RolServicio implements IRolServicio {

    @Autowired
    private RolRepositorio rolRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Override
    public List<Rol> listar() {
        return rolRepositorio.findAll();
    }

    @Override
    public Rol guardar(Rol rol) {
        return rolRepositorio.save(rol);
    }

    @Override
    public Rol buscarId(Integer id) {
        return rolRepositorio.findById(id).orElse(null);
    }

    @Override
    public void eliminar(Integer id) {
        rolRepositorio.deleteById(id);
    }

    @Override
    public Rol buscarPorNombre(String nombre) {
        return rolRepositorio.findByNombreIgnoreCase(nombre).orElse(null);
    }

    @Override
    public boolean estaEnUso(Integer idRol) {
        return usuarioRepositorio.existeUsuarioConRol(idRol);
    }
}
