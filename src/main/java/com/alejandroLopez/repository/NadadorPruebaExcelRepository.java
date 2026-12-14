package com.alejandroLopez.repository;

import com.alejandroLopez.model.NadadorPruebaExcel;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NadadorPruebaExcelRepository
        extends JpaRepository<NadadorPruebaExcel, Long> {

    // Opcional: pruebas de un nadador
    List<NadadorPruebaExcel> findByNadadorId(Long nadadorId);

    // Opcional: nadadores de una prueba
    List<NadadorPruebaExcel> findByPruebaId(Long pruebaId);
    @Modifying
    @Transactional
    @Query("""
        DELETE FROM NadadorPruebaExcel n
        WHERE n.nadador.id = :nadadorId
          AND n.prueba.id = :pruebaId
    """)
    void deleteByNadadorIdAndPruebaId(Long nadadorId, Long pruebaId);
}
