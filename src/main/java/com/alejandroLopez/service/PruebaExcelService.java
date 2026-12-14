package com.alejandroLopez.service;

import com.alejandroLopez.model.PruebaExcel;
import com.alejandroLopez.repository.PruebaExcelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PruebaExcelService {

    private final PruebaExcelRepository repository;

    public PruebaExcelService(PruebaExcelRepository repository) {
        this.repository = repository;
    }

    public List<PruebaExcel> findAll() {
        return repository.findAll();
    }

    public PruebaExcel findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prueba no encontrada"));
    }

    public PruebaExcel save(PruebaExcel prueba) {
        return repository.save(prueba);
    }

    public PruebaExcel update(Long id, PruebaExcel data) {
        PruebaExcel existing = findById(id);
        existing.setNombre(data.getNombre());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
