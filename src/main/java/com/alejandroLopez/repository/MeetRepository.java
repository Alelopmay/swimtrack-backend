package com.alejandroLopez.repository;

import com.alejandroLopez.model.Meet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface MeetRepository extends JpaRepository<Meet, Long> {

    Optional<Meet> findByName(String name);
    @Query(
            value =
                    "SELECT " +
                            " m.id AS meet_id, " +
                            " m.name AS meet_name, " +
                            " m.city AS meet_city, " +
                            " m.start_date, " +
                            " m.end_date, " +
                            " m.pool_type, " +

                            " e.id AS event_id, " +
                            " e.external_id AS event_external_id, " +
                            " e.distance, " +
                            " CAST(e.distance AS INT) AS distance_int, " +

                            " e.stroke, " +
                            " e.gender AS event_gender, " +
                            " e.round, " +

                            " s.id AS swimmer_id, " +
                            " s.external_id AS swimmer_external_id, " +
                            " s.firstname, " +
                            " s.lastname, " +
                            " s.birthdate, " +
                            " s.gender AS swimmer_gender, " +

                            " c.id AS club_id, " +
                            " c.external_id AS club_external_id, " +
                            " c.name AS club_name, " +

                            " r.id AS result_id, " +
                            " r.external_id AS result_external_id, " +
                            " r.time, " +
                            " r.lane, " +
                            " r.heat, " +
                            " r.rank, " +
                            " r.dsq, " +
                            " r.entry_course " +

                            "FROM meet m " +
                            "LEFT JOIN events e ON e.meet_id = m.id " +
                            "LEFT JOIN results r ON r.event_id = e.id " +
                            "LEFT JOIN swimmers s ON s.id = r.swimmer_id " +
                            "LEFT JOIN clubs c ON c.id = s.club_id " +

                            "WHERE m.id = :meetId " +

                            "ORDER BY distance_int, e.stroke, s.lastname, s.firstname ",
            nativeQuery = true
    )
    List<Object[]> getFullMeet(@Param("meetId") Long meetId);


}
