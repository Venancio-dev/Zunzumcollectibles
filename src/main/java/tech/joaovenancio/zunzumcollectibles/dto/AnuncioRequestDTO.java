package tech.joaovenancio.zunzumcollectibles.dto;

import lombok.*;
import tech.joaovenancio.zunzumcollectibles.model.Anuncio;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnuncioRequestDTO {
    private String nomeCarta;
    private String jogo;
    private String descricao;
}
