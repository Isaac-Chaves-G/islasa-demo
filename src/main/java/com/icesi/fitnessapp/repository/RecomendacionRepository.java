package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.Recomendacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface RecomendacionRepository extends JpaRepository<Recomendacion, Long> {
    List<Recomendacion> findByUsuario_IdUsuario(Long idUsuario);
    List<Recomendacion> findByEntrenador_IdUsuario(Long idEntrenador);
}
