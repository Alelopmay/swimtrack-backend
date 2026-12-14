package com.alejandroLopez.Controller;

import com.alejandroLopez.model.NadadorCompeticionExcel;
import com.alejandroLopez.service.NadadorCompeticionExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nadadores-competicion")
@CrossOrigin(origins = "*")
public class NadadorCompeticionExcelController {

    private final NadadorCompeticionExcelService service;

    public NadadorCompeticionExcelController(NadadorCompeticionExcelService service) {
        this.service = service;
    }

    // GET ALL
    @GetMapping
    public List<NadadorCompeticionExcel> getAll() {
        return service.findAll();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<NadadorCompeticionExcel> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // CREATE
    @PostMapping
    public ResponseEntity<NadadorCompeticionExcel> create(
            @RequestBody NadadorCompeticionExcel nadadorCompeticion) {
        return ResponseEntity.ok(service.save(nadadorCompeticion));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<NadadorCompeticionExcel> update(
            @PathVariable Long id,
            @RequestBody NadadorCompeticionExcel data) {
        return ResponseEntity.ok(service.update(id, data));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // 🔍 EXTRA: nadadores por competición
    @GetMapping("/competicion/{competicionId}")
    public List<NadadorCompeticionExcel> getByCompeticion(
            @PathVariable Long competicionId) {
        return service.findByCompeticion(competicionId);
    }

    // 🔍 EXTRA: competiciones por nadador
    @GetMapping("/nadador/{nadadorId}")
    public List<NadadorCompeticionExcel> getByNadador(
            @PathVariable Long nadadorId) {
        return service.findByNadador(nadadorId);
    }

}
