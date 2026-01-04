package hu.mik.prog5.webapp.repository;

import hu.mik.prog5.webapp.entity.Sitter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SitterRepository extends JpaRepository<Sitter, Long> {

    Optional<Sitter> findByUserUsername(String username);

    List<Sitter> findByApprovedTrue();

    List<Sitter> findByCityAndApprovedTrue(String city);
}