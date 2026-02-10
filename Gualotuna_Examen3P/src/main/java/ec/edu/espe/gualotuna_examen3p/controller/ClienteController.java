package ec.edu.espe.gualotuna_examen3p.controller;

import ec.edu.espe.gualotuna_examen3p.model.Cliente;
import ec.edu.espe.gualotuna_examen3p.repository.ClienteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@CrossOrigin(origins = "*")  // Para permitir frontend
public class ClienteController {
    private final ClienteRepository repo;

    public ClienteController(ClienteRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ResponseEntity<List<Cliente>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> getById(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Cliente cliente) {
        // Validar si identificación ya existe
        if (repo.findByIdentificacion(cliente.getIdentificacion()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("La identificación " + cliente.getIdentificacion() + " ya existe");
        }

        Cliente saved = repo.save(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Cliente cliente) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Verificar si otra persona tiene la misma identificación
        repo.findByIdentificacion(cliente.getIdentificacion())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new RuntimeException("La identificación ya está en uso por otro cliente");
                    }
                });

        cliente.setId(id);
        Cliente updated = repo.save(cliente);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}