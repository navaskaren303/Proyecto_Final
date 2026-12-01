package Parcial.edu.java.repositorio;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import Parcial.edu.java.modelo.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario,Integer>{

	Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);

    Optional<Usuario> findByCorreo(String correo);

    @Query("select count(u) > 0 from Usuario u where u.idRol.idRol = :idRol")
    boolean existeUsuarioConRol(@Param("idRol") int idRol);
}
