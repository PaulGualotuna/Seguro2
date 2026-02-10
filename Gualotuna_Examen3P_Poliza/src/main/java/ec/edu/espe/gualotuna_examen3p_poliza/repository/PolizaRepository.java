package ec.edu.espe.gualotuna_examen3p_poliza.repository;

import ec.edu.espe.gualotuna_examen3p_poliza.model.Poliza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PolizaRepository extends JpaRepository<Poliza, Long> {
    Optional<Poliza> findByNumeroPoliza(String numeroPoliza);

    List<Poliza> findByClienteId(Long clienteId);

    List<Poliza> findByPlanId(Long planId);

    List<Poliza> findByEstado(String estado);

    @Query("SELECT p FROM Poliza p WHERE p.clienteId = :clienteId AND p.estado = 'ACTIVA'")
    List<Poliza> findActiveByClienteId(@Param("clienteId") Long clienteId);
}