package ec.edu.espe.gualotuna_examen3p_poliza.controller;

import ec.edu.espe.gualotuna_examen3p_poliza.model.Poliza;
import ec.edu.espe.gualotuna_examen3p_poliza.repository.PolizaRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/polizas")
@CrossOrigin(origins = "*")
public class PolizaController {

    private final PolizaRepository repo;
    private final RestTemplate restTemplate;

    @Value("${cliente.service.url:http://localhost:8001}")
    private String clienteServiceUrl;

    @Value("${plan.service.url:http://localhost:8002}")
    private String planServiceUrl;

    public PolizaController(PolizaRepository repo) {
        this.repo = repo;
        this.restTemplate = new RestTemplate();
    }

    @GetMapping
    public ResponseEntity<List<Poliza>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Poliza> getById(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Poliza>> getByClienteId(@PathVariable Long clienteId) {
        List<Poliza> polizas = repo.findByClienteId(clienteId);
        return ResponseEntity.ok(polizas);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Poliza poliza) {
        try {
            // Validar que el número de póliza sea único
            if (repo.findByNumeroPoliza(poliza.getNumeroPoliza()).isPresent()) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "El número de póliza '" + poliza.getNumeroPoliza() + "' ya existe"
                );
            }

            // Validar que cliente existe
            if (!clienteExists(poliza.getClienteId())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "El cliente con ID " + poliza.getClienteId() + " no existe"
                );
            }

            // Validar que plan existe
            if (!planExists(poliza.getPlanId())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "El plan con ID " + poliza.getPlanId() + " no existe"
                );
            }

            // Validar fechas
            if (poliza.getFechaFin().isBefore(poliza.getFechaInicio())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "La fecha fin debe ser posterior a la fecha inicio"
                );
            }

            // Validar que fecha inicio sea hoy o en el futuro
            if (poliza.getFechaInicio().isBefore(LocalDate.now())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "La fecha inicio debe ser hoy o en el futuro"
                );
            }

            Poliza saved = repo.save(poliza);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (HttpClientErrorException e) {
            HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());
            return buildErrorResponse(status, e.getStatusText());
        } catch (Exception e) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Poliza poliza) {
        try {
            if (!repo.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            // Validar que cliente existe (si se está actualizando)
            if (poliza.getClienteId() != null && !clienteExists(poliza.getClienteId())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "El cliente con ID " + poliza.getClienteId() + " no existe"
                );
            }

            // Validar que plan existe (si se está actualizando)
            if (poliza.getPlanId() != null && !planExists(poliza.getPlanId())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "El plan con ID " + poliza.getPlanId() + " no existe"
                );
            }

            // Validar que otro registro no tenga el mismo número de póliza
            repo.findByNumeroPoliza(poliza.getNumeroPoliza())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(id)) {
                            throw new RuntimeException("El número de póliza ya está en uso por otra póliza");
                        }
                    });

            // Validar fechas
            if (poliza.getFechaFin().isBefore(poliza.getFechaInicio())) {
                return buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "La fecha fin debe ser posterior a la fecha inicio"
                );
            }

            poliza.setId(id);
            Poliza updated = repo.save(poliza);
            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Métodos auxiliares
    private boolean clienteExists(Long clienteId) {
        try {
            String url = clienteServiceUrl + "/clientes/" + clienteId;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean planExists(Long planId) {
        try {
            String url = planServiceUrl + "/planes/" + planId;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", status.value());
        error.put("error", status.getReasonPhrase());
        error.put("message", message);

        return ResponseEntity.status(status).body(error);
    }
}