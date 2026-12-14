package com.alejandroLopez.Controller;

import com.alejandroLopez.model.NadadorExcel;
import com.alejandroLopez.service.NadadorExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nadadores")
@CrossOrigin(origins = "*")
public class NadadorExcelController {

    private final NadadorExcelService service;

    public NadadorExcelController(NadadorExcelService service) {
        this.service = service;
    }

    // GET ALL
    @GetMapping
    public List<NadadorExcel> getAll() {
        return service.findAll();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<NadadorExcel> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // CREATE
    @PostMapping
    public ResponseEntity<NadadorExcel> create(@RequestBody NadadorExcel nadador) {
        return ResponseEntity.ok(service.save(nadador));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<NadadorExcel> update(
            @PathVariable Long id,
            @RequestBody NadadorExcel nadador) {
        return ResponseEntity.ok(service.update(id, nadador));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
