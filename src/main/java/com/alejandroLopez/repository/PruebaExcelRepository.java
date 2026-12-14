package com.alejandroLopez.repository;

import com.alejandroLopez.model.PruebaExcel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PruebaExcelRepository extends JpaRepository<PruebaExcel, Long> {
}
