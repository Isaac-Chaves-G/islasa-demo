package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.RutinaEjercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface RutinaEjercicioRepository extends JpaRepository<RutinaEjercicio, Long> {
    List<RutinaEjercicio> findByRutina_IdRutinaOrderByOrden(Long idRutina);
}
