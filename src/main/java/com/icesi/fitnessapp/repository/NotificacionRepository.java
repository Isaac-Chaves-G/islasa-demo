package com.icesi.fitnessapp.repository;
import com.icesi.fitnessapp.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByUsuario_IdUsuario(Long idUsuario);
    List<Notificacion> findByUsuario_IdUsuarioAndLeidaFalse(Long idUsuario);
    List<Notificacion> findByUsuario_IdUsuarioOrderByFechaHoraDesc(Long idUsuario);
}
