package com.alejandroLopez.repository;

import com.alejandroLopez.model.Swimmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SwimmerRepository extends JpaRepository<Swimmer, Long> {

    Optional<Swimmer> findByExternalId(String externalId);

    Optional<Swimmer> findByFirstnameAndLastname(String firstname, String lastname);
    List<Swimmer> findByClubName(String name);

}
