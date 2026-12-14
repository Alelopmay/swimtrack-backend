package com.alejandroLopez.repository;

import com.alejandroLopez.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {

    Optional<Club> findByName(String name);
    Optional<Club> findByExternalId(String externalId);

}
