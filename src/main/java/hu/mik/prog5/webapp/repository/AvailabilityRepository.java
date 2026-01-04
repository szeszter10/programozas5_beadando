package hu.mik.prog5.webapp.repository;

import hu.mik.prog5.webapp.entity.Availability;
import hu.mik.prog5.webapp.entity.Sitter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    List<Availability> findBySitter(Sitter sitter);
}