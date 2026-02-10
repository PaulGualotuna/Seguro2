package ec.edu.espe.gualotuna_examen3p_poliza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "polizas")
public class Poliza {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de póliza es obligatorio")
    @Size(min = 5, max = 50, message = "El número de póliza debe tener entre 5 y 50 caracteres")
    @Column(unique = true, nullable = false)
    private String numeroPoliza;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @FutureOrPresent(message = "La fecha de inicio debe ser hoy o en el futuro")
    @Column(nullable = false)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    @Future(message = "La fecha de fin debe ser en el futuro")
    @Column(nullable = false)
    private LocalDate fechaFin;

    @NotNull(message = "La prima mensual es obligatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "La prima mensual debe ser mayor a 0")
    @Column(nullable = false)
    private Double primaMensual;

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "ACTIVA|CANCELADA", message = "El estado debe ser ACTIVA o CANCELADA")
    @Column(nullable = false)
    private String estado;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @NotNull(message = "El ID del plan es obligatorio")
    @Column(name = "plan_id", nullable = false)
    private Long planId;

    // Constructores
    public Poliza() {}

    public Poliza(String numeroPoliza, LocalDate fechaInicio, LocalDate fechaFin,
                  Double primaMensual, String estado, Long clienteId, Long planId) {
        this.numeroPoliza = numeroPoliza;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.primaMensual = primaMensual;
        this.estado = estado;
        this.clienteId = clienteId;
        this.planId = planId;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroPoliza() { return numeroPoliza; }
    public void setNumeroPoliza(String numeroPoliza) { this.numeroPoliza = numeroPoliza; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public Double getPrimaMensual() { return primaMensual; }
    public void setPrimaMensual(Double primaMensual) { this.primaMensual = primaMensual; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    @Override
    public String toString() {
        return "Poliza{" +
                "id=" + id +
                ", numeroPoliza='" + numeroPoliza + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", primaMensual=" + primaMensual +
                ", estado='" + estado + '\'' +
                ", clienteId=" + clienteId +
                ", planId=" + planId +
                '}';
    }
}