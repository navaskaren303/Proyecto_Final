package Parcial.edu.java.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import Parcial.edu.java.modelo.Rol;

public interface RolRepositorio extends JpaRepository<Rol, Integer>{

	Optional<Rol> findByNombreIgnoreCase(String nombre);

}
