package hu.mik.prog5.webapp.repository;
import hu.mik.prog5.webapp.entity.Dog;
import hu.mik.prog5.webapp.entity.Owner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DogRepository extends JpaRepository<Dog, Long> {

    List<Dog> findByOwner(Owner owner);
}