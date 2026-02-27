package tech.joaovenancio.zunzumcollectibles.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tech.joaovenancio.zunzumcollectibles.dto.AnuncioHomeDTO;
import tech.joaovenancio.zunzumcollectibles.model.Anuncio;
import tech.joaovenancio.zunzumcollectibles.service.AnuncioService;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor  // ← isso injeta o service automaticamente via Lombok
public class HomeController {

    private final AnuncioService anuncioService;  // ← injetado!

    @GetMapping({"/", "/home", "/index"})
    public String home(Model model) {
        // Busca 2 anúncios mais recentes de cada jogo
        List<Anuncio> pokemonList = anuncioService.buscarAleatoriosPorJogo("Pokémon TCG", 2);
        List<Anuncio> magicList = anuncioService.buscarAleatoriosPorJogo("Magic: The Gathering", 2);
        List<Anuncio> yugiohList = anuncioService.buscarAleatoriosPorJogo("Yu-Gi-Oh!", 2);

        // Calcula URLs e converte para DTO (para evitar chamada no HTML)
        List<AnuncioHomeDTO> pokemon = pokemonList.stream()
                .map(a -> new AnuncioHomeDTO(a.getId(), a.getNomeCarta(), a.getJogo(), anuncioService.getUrlFoto(a)))
                .collect(Collectors.toList());
        List<AnuncioHomeDTO> magic = magicList.stream()
                .map(a -> new AnuncioHomeDTO(a.getId(), a.getNomeCarta(), a.getJogo(), anuncioService.getUrlFoto(a)))
                .collect(Collectors.toList());
        List<AnuncioHomeDTO> yugioh = yugiohList.stream()
                .map(a -> new AnuncioHomeDTO(a.getId(), a.getNomeCarta(), a.getJogo(), anuncioService.getUrlFoto(a)))
                .collect(Collectors.toList());

        model.addAttribute("pokemonAnuncios", pokemon);
        model.addAttribute("magicAnuncios", magic);
        model.addAttribute("yugiohAnuncios", yugioh);

        return "home";  // ← nome do template sem .html
    }
}
