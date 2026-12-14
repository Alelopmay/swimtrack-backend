package com.alejandroLopez.Controller;

import com.alejandroLopez.model.PruebaExcel;
import com.alejandroLopez.service.PruebaExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pruebas")
@CrossOrigin(origins = "*")
public class PruebaExcelController {

    private final PruebaExcelService service;

    public PruebaExcelController(PruebaExcelService service) {
        this.service = service;
    }

    // GET ALL
    @GetMapping
    public List<PruebaExcel> getAll() {
        return service.findAll();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<PruebaExcel> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // CREATE
    @PostMapping
    public ResponseEntity<PruebaExcel> create(@RequestBody PruebaExcel prueba) {
        return ResponseEntity.ok(service.save(prueba));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<PruebaExcel> update(
            @PathVariable Long id,
            @RequestBody PruebaExcel prueba) {
        return ResponseEntity.ok(service.update(id, prueba));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
