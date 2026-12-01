package Parcial.edu.java.servicio;

import java.util.List;

import Parcial.edu.java.modelo.Usuario;

public interface IUsuarioServicio {

	Usuario buscarPorLogin(String login);

	Usuario buscarPorCorreo(String correo);

    List<Usuario> listar();

    Usuario guardar(Usuario usuario);

    Usuario actualizar(Usuario usuario, String claveNueva);

    Usuario buscarId(Integer id);

    void eliminar(Integer id);

    boolean cambiarContrasena(String login, String claveActual, String claveNueva);
}

