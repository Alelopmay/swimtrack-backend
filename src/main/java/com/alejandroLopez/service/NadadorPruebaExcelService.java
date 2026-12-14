package com.alejandroLopez.service;

import com.alejandroLopez.model.NadadorPruebaExcel;
import com.alejandroLopez.repository.NadadorPruebaExcelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NadadorPruebaExcelService {

    private final NadadorPruebaExcelRepository repository;

    public NadadorPruebaExcelService(NadadorPruebaExcelRepository repository) {
        this.repository = repository;
    }

    public List<NadadorPruebaExcel> findAll() {
        return repository.findAll();
    }

    public NadadorPruebaExcel findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Relación Nadador-Prueba no encontrada"));
    }

    public NadadorPruebaExcel save(NadadorPruebaExcel nadadorPrueba) {
        return repository.save(nadadorPrueba);
    }

    public NadadorPruebaExcel update(Long id, NadadorPruebaExcel data) {
        NadadorPruebaExcel existing = findById(id);
        existing.setParticipa(data.getParticipa());
        existing.setNadador(data.getNadador());
        existing.setPrueba(data.getPrueba());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<NadadorPruebaExcel> findByNadador(Long nadadorId) {
        return repository.findByNadadorId(nadadorId);
    }

    public List<NadadorPruebaExcel> findByPrueba(Long pruebaId) {
        return repository.findByPruebaId(pruebaId);
    }
    public void deleteByNadadorAndPrueba(Long nadadorId, Long pruebaId) {
        repository.deleteByNadadorIdAndPruebaId(nadadorId, pruebaId);
    }
}
