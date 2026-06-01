package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface AsignacionRepository extends JpaRepository<Asignacion, Long> {
    List<Asignacion> findByEntrenador_IdUsuario(Long idEntrenador);
    List<Asignacion> findByUsuario_IdUsuario(Long idUsuario);
    boolean existsByEntrenador_IdUsuarioAndUsuario_IdUsuario(Long idEntrenador, Long idUsuario);
}
