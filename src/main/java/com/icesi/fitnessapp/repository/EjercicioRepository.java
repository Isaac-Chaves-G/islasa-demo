package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.Ejercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface EjercicioRepository extends JpaRepository<Ejercicio, Long> {
    List<Ejercicio> findByEsPredefinidoTrue();
    List<Ejercicio> findByCreadoPor(Long idUsuario);
    List<Ejercicio> findByTipo(String tipo);
}
