package tech.joaovenancio.zunzumcollectibles.dto;

import lombok.*;
import tech.joaovenancio.zunzumcollectibles.model.Anuncio;
import tech.joaovenancio.zunzumcollectibles.model.OwnerModel;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnuncioResponseDTO {

    private Long id;
    private String nomeCarta;
    private String jogo;
    private String descricao;
    private String caminhoFoto;
    private String nomeOwner;
    private String fotoOwner;  // photoURL do OwnerModel
    private LocalDateTime dataCriacao;
    private LocalDateTime ultimaAtualizacao;

    public static AnuncioResponseDTO fromEntity(Anuncio anuncio) {
        OwnerModel owner = anuncio.getOwner();

        return AnuncioResponseDTO.builder()
                .id(anuncio.getId())
                .nomeCarta(anuncio.getNomeCarta())
                .jogo(anuncio.getJogo())
                .descricao(anuncio.getDescricao())
                .caminhoFoto(anuncio.getCaminhoFoto())
                .nomeOwner(owner != null ? owner.getDisplayName() : "Anônimo")
                .fotoOwner(owner != null ? owner.getPhotoURL() : null)
                .dataCriacao(anuncio.getDataCriacao())
                .ultimaAtualizacao(anuncio.getUltimaAtualizacao())
                .build();
    }
}
