package ec.edu.espe.gualotuna_examen3p_plan.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "planes_seguro")
public class PlanSeguro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El tipo es obligatorio")
    @Pattern(regexp = "VIDA|AUTO|SALUD", message = "El tipo debe ser VIDA, AUTO o SALUD")
    @Column(nullable = false)
    private String tipo;

    @NotNull(message = "La prima base es obligatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "La prima base debe ser mayor a 0")
    @DecimalMax(value = "10000.0", message = "La prima base no puede exceder 10000")
    @Column(nullable = false)
    private Double primaBase;

    @NotNull(message = "La cobertura máxima es obligatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "La cobertura máxima debe ser mayor a 0")
    @Column(nullable = false)
    private Double coberturaMax;

    // Constructores
    public PlanSeguro() {}

    public PlanSeguro(String nombre, String tipo, Double primaBase, Double coberturaMax) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.primaBase = primaBase;
        this.coberturaMax = coberturaMax;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Double getPrimaBase() { return primaBase; }
    public void setPrimaBase(Double primaBase) { this.primaBase = primaBase; }

    public Double getCoberturaMax() { return coberturaMax; }
    public void setCoberturaMax(Double coberturaMax) { this.coberturaMax = coberturaMax; }

    @Override
    public String toString() {
        return "PlanSeguro{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipo + '\'' +
                ", primaBase=" + primaBase +
                ", coberturaMax=" + coberturaMax +
                '}';
    }
}