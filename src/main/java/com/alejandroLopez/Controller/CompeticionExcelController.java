package com.alejandroLopez.Controller;

import com.alejandroLopez.model.CompeticionExcel;
import com.alejandroLopez.service.CompeticionExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competiciones")
@CrossOrigin(origins = "*")
public class CompeticionExcelController {

    private final CompeticionExcelService service;

    public CompeticionExcelController(CompeticionExcelService service) {
        this.service = service;
    }

    @GetMapping
    public List<CompeticionExcel> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompeticionExcel> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<CompeticionExcel> create(@RequestBody CompeticionExcel competicion) {
        return ResponseEntity.ok(service.save(competicion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompeticionExcel> update(
            @PathVariable Long id,
            @RequestBody CompeticionExcel competicion) {
        return ResponseEntity.ok(service.update(id, competicion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{competicionId}/full-info")
    public ResponseEntity<List<Object[]>> getFullInfo(
            @PathVariable Long competicionId
    ) {
        return ResponseEntity.ok(
                service.getCompeticionNadadoresPruebas(competicionId)
        );
    }


}
