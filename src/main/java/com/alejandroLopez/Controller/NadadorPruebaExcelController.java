package com.alejandroLopez.Controller;

import com.alejandroLopez.model.NadadorPruebaExcel;
import com.alejandroLopez.service.NadadorPruebaExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nadadores-pruebas")
@CrossOrigin(origins = "*")
public class NadadorPruebaExcelController {

    private final NadadorPruebaExcelService service;

    public NadadorPruebaExcelController(NadadorPruebaExcelService service) {
        this.service = service;
    }

    // GET ALL
    @GetMapping
    public List<NadadorPruebaExcel> getAll() {
        return service.findAll();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<NadadorPruebaExcel> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // CREATE
    @PostMapping
    public ResponseEntity<NadadorPruebaExcel> create(
            @RequestBody NadadorPruebaExcel nadadorPrueba) {
        return ResponseEntity.ok(service.save(nadadorPrueba));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<NadadorPruebaExcel> update(
            @PathVariable Long id,
            @RequestBody NadadorPruebaExcel data) {
        return ResponseEntity.ok(service.update(id, data));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteByNadadorAndPrueba(
            @RequestParam Long nadadorId,
            @RequestParam Long pruebaId) {

        service.deleteByNadadorAndPrueba(nadadorId, pruebaId);
        return ResponseEntity.noContent().build();
    }


    // 🔍 EXTRA: pruebas de un nadador
    @GetMapping("/nadador/{nadadorId}")
    public List<NadadorPruebaExcel> getByNadador(@PathVariable Long nadadorId) {
        return service.findByNadador(nadadorId);
    }

    // 🔍 EXTRA: nadadores de una prueba
    @GetMapping("/prueba/{pruebaId}")
    public List<NadadorPruebaExcel> getByPrueba(@PathVariable Long pruebaId) {
        return service.findByPrueba(pruebaId);
    }
}
