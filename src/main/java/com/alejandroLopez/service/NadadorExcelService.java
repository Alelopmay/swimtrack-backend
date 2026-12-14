
package com.alejandroLopez.service;

import com.alejandroLopez.model.NadadorExcel;
import com.alejandroLopez.repository.NadadorExcelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NadadorExcelService {

    private final NadadorExcelRepository repository;
    private final NadadorSyncService nadadorSyncService;

    public NadadorExcelService(
            NadadorExcelRepository repository,
            NadadorSyncService nadadorSyncService
    ) {
        this.repository = repository;
        this.nadadorSyncService = nadadorSyncService;
    }

    public List<NadadorExcel> findAll() {
        return repository.findAll();
    }

    public NadadorExcel findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Nadador no encontrado: " + id));
    }

    @Transactional
    public NadadorExcel save(NadadorExcel nadador) {
        return nadadorSyncService.sincronizarDesdeExcel(nadador);
    }

    @Transactional
    public NadadorExcel update(Long id, NadadorExcel data) {

        NadadorExcel existente = findById(id);

        existente.setNombre(data.getNombre());
        existente.setSexo(data.getSexo());
        existente.setTipoLicencia(data.getTipoLicencia());
        existente.setFechaNacimiento(data.getFechaNacimiento());

        return nadadorSyncService.sincronizarDesdeExcel(existente);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
