package ec.edu.espe.gualotuna_examen3p_plan.controller;

import ec.edu.espe.gualotuna_examen3p_plan.model.PlanSeguro;
import ec.edu.espe.gualotuna_examen3p_plan.repository.PlanSeguroRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/planes")
@CrossOrigin(origins = "*")
public class PlanSeguroController {

    private final PlanSeguroRepository repo;

    public PlanSeguroController(PlanSeguroRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ResponseEntity<List<PlanSeguro>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanSeguro> getById(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PlanSeguro> create(@Valid @RequestBody PlanSeguro plan) {
        PlanSeguro saved = repo.save(plan);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody PlanSeguro plan) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        plan.setId(id);
        PlanSeguro updated = repo.save(plan);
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