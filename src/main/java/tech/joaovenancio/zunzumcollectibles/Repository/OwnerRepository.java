package tech.joaovenancio.zunzumcollectibles.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.joaovenancio.zunzumcollectibles.model.OwnerModel;
import java.util.Optional;

public interface OwnerRepository extends JpaRepository<OwnerModel, Long> {
    Optional<OwnerModel> findByUid(String uid);
    Optional<OwnerModel> findByEmail(String email);
}