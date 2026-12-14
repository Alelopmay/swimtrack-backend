package com.alejandroLopez.repository;

import com.alejandroLopez.model.NadadorExcel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NadadorExcelRepository extends JpaRepository<NadadorExcel, Long> {
}
