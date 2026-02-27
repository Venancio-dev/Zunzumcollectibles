package tech.joaovenancio.zunzumcollectibles.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "anuncios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private OwnerModel owner;

    @Column(nullable = false)
    private String nomeCarta;

    @Column(nullable = false)
    private String jogo;  // "Pokémon TCG", "Magic: The Gathering", etc.

    @Lob
    private String descricao;

    private String caminhoFoto;  // nome do arquivo salvo, ex: "uuid.jpg"

    private LocalDateTime dataCriacao = LocalDateTime.now();

    private LocalDateTime ultimaAtualizacao;

    @PreUpdate
    public void atualizarData() {
        this.ultimaAtualizacao = LocalDateTime.now();
    }
}