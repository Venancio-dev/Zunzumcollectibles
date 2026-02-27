package tech.joaovenancio.zunzumcollectibles.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.joaovenancio.zunzumcollectibles.model.Anuncio;

import java.util.List;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {
    List<Anuncio> findByOwnerId(Long ownerId);
    List<Anuncio> findByJogoOrderByDataCriacaoDesc(String jogo);
}
