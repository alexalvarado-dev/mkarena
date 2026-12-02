package com.mkarena.repo;
import com.mkarena.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findByRolOrderByNombre(Rol rol);
    boolean existsByEmail(String email);
}
