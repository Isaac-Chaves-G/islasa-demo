package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.RegistroProgreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
@Repository
public interface RegistroProgresoRepository extends JpaRepository<RegistroProgreso, Long> {
    List<RegistroProgreso> findByUsuario_IdUsuario(Long idUsuario);
    List<RegistroProgreso> findByUsuario_IdUsuarioAndFechaBetween(Long idUsuario, LocalDate desde, LocalDate hasta);
}
