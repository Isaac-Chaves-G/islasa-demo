package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.Rutina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface RutinaRepository extends JpaRepository<Rutina, Long> {
    List<Rutina> findByUsuario_IdUsuario(Long idUsuario);
    List<Rutina> findByUsuario_IdUsuarioIn(List<Long> idsUsuarios);
    List<Rutina> findByEntrenador_IdUsuario(Long idEntrenador);
    List<Rutina> findByEsPlantillaTrue();
}
