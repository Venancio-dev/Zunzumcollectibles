package tech.joaovenancio.zunzumcollectibles.repository;

import lombok.Data;

@Data
public class AnuncioHomeDTO {
    private Long id;
    private String nomeCarta;
    private String jogo;
    private String urlFoto;

    public AnuncioHomeDTO(Long id, String nomeCarta, String jogo, String urlFoto) {
        this.id = id;
        this.nomeCarta = nomeCarta;
        this.jogo = jogo;
        this.urlFoto = urlFoto;
    }
}