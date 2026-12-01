package Parcial.edu.java.servicio;

import java.util.List;

import Parcial.edu.java.modelo.Rol;

public interface IRolServicio {

	List<Rol> listar();

    Rol guardar(Rol rol);

    Rol buscarId(Integer id);

    void eliminar(Integer id);

    Rol buscarPorNombre(String nombre);

    boolean estaEnUso(Integer idRol);

}
