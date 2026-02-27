package tech.joaovenancio.zunzumcollectibles.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tech.joaovenancio.zunzumcollectibles.dto.AnuncioRequestDTO;
import tech.joaovenancio.zunzumcollectibles.model.Anuncio;
import tech.joaovenancio.zunzumcollectibles.model.OwnerModel;
import tech.joaovenancio.zunzumcollectibles.service.AnuncioService;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/anuncios")
@RequiredArgsConstructor
public class AnuncioController {

    private final AnuncioService anuncioService;

    @GetMapping("/novo")
    public String mostrarFormularioNovo(Model model) {
        System.out.println(">>> Acessando formulário de novo anúncio <<<");

        model.addAttribute("anuncioDTO", new AnuncioRequestDTO());
        model.addAttribute("jogos", List.of(
                "Magic: The Gathering",
                "Pokémon TCG",
                "Yu-Gi-Oh!",
                "One Piece TCG"
        ));

        return "anuncios/form-novo";
    }

    @PostMapping
    public String criarAnuncio(
            @Valid @ModelAttribute("anuncioDTO") AnuncioRequestDTO dto,
            BindingResult result,
            @RequestParam("foto") MultipartFile foto,
            RedirectAttributes redirectAttributes) {

        System.out.println(">>> POST /anuncios chamado <<<");
        System.out.println("Foto null? " + (foto == null));
        if (foto != null) {
            System.out.println("Nome: " + foto.getOriginalFilename());
            System.out.println("Tamanho: " + foto.getSize());
            System.out.println("Vazio? " + foto.isEmpty());
        }

        if (result.hasErrors() || foto == null || foto.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Preencha todos os campos obrigatórios, incluindo a foto.");
            return "redirect:/anuncios/novo";
        }

        try {
            OwnerModel ownerFake = new OwnerModel();
            ownerFake.setDisplayName("Anônimo Teste");
            ownerFake.setUid("fake-test-" + System.currentTimeMillis());

            Anuncio criado = anuncioService.criar(dto, foto, ownerFake);
            redirectAttributes.addFlashAttribute("success", "Anúncio criado com sucesso!");
            return "redirect:/anuncios/" + criado.getId();
        } catch (Exception e) {
            System.out.println("ERRO AO CRIAR ANÚNCIO: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Erro ao criar anúncio: " + e.getMessage());
            return "redirect:/anuncios/novo";
        }
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        System.out.println(">>> Acessando detalhes do anúncio ID: " + id);

        Anuncio anuncio = anuncioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Anúncio não encontrado"));

        model.addAttribute("anuncio", anuncio);
        model.addAttribute("urlFoto", anuncioService.getUrlFoto(anuncio));

        return "anuncios/detalhe";
    }
}