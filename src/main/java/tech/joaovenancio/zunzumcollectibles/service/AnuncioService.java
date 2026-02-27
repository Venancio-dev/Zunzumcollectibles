package tech.joaovenancio.zunzumcollectibles.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tech.joaovenancio.zunzumcollectibles.dto.AnuncioRequestDTO;
import tech.joaovenancio.zunzumcollectibles.model.Anuncio;
import tech.joaovenancio.zunzumcollectibles.model.OwnerModel;
import tech.joaovenancio.zunzumcollectibles.repository.AnuncioRepository;
import tech.joaovenancio.zunzumcollectibles.repository.OwnerRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnuncioService {

    private final AnuncioRepository anuncioRepository;
    private final OwnerRepository ownerRepository;

    // Pasta onde as fotos serão salvas (fora do classpath, na raiz do projeto quando roda)
    private static final String UPLOAD_DIR = "./uploads/anuncios/";
    private static final String URL_BASE = "/uploads/anuncios/";

    @Transactional
    public Anuncio criar(AnuncioRequestDTO dto, MultipartFile foto, OwnerModel owner) throws IOException {
        Anuncio anuncio = Anuncio.builder()
                .nomeCarta(dto.getNomeCarta())
                .jogo(dto.getJogo())
                .descricao(dto.getDescricao())
                .build();

        // Salva o owner ANTES de associar (resolve o transient exception)
        if (owner != null) {
            if (owner.getId() == null) {
                owner = ownerRepository.save(owner);
            }
            anuncio.setOwner(owner);
        }

        // Foto obrigatória
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("A foto da carta é obrigatória");
        }

        String nomeFoto = salvarFoto(foto);
        anuncio.setCaminhoFoto(nomeFoto);

        return anuncioRepository.save(anuncio);
    }

    // Método auxiliar para salvar foto no disco
    private String salvarFoto(MultipartFile foto) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = foto.getOriginalFilename();
        String extensao = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extensao = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String nomeArquivo = UUID.randomUUID().toString() + extensao;
        Path destino = uploadPath.resolve(nomeArquivo);
        Files.copy(foto.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        return nomeArquivo;
    }

    // Busca anúncio por ID
    public Optional<Anuncio> buscarPorId(Long id) {
        return anuncioRepository.findById(id);
    }

    // Monta URL completa da foto
    public String getUrlFoto(Anuncio anuncio) {
        if (anuncio.getCaminhoFoto() == null || anuncio.getCaminhoFoto().isBlank()) {
            return "/images/placeholder-carta.jpg"; // crie essa imagem em static/images/
        }
        return URL_BASE + anuncio.getCaminhoFoto();
    }

    // Lista todos os anúncios (se precisar para /anuncios)
    public List<Anuncio> listarTodos() {
        return anuncioRepository.findAll();
    }

    public List<Anuncio> buscarAleatoriosPorJogo(String jogo, int limite) {
        return anuncioRepository.findByJogoOrderByDataCriacaoDesc(jogo)
                .stream()
                .limit(limite)
                .collect(Collectors.toList());
    }

}