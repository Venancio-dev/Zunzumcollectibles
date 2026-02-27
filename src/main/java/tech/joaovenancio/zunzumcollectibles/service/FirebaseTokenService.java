package tech.joaovenancio.zunzumcollectibles.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável por encapsular a lógica de validação do ID Token do Firebase.
 * O objetivo é fornecer um método simples que retorna o UID do usuário autenticado
 * ou null em caso de falha (token ausente, expirado ou inválido).
 * Para proteger uma rota, use:
 *
 *    // Injeta o serviço de validação de token para reuso
 *    private final FirebaseTokenService tokenService;
 *
 *    // Nome do cookie que armazena o ID Token
 *    private static final String TOKEN_COOKIE_NAME = "firebase_id_token";
 *
 *    @GetMapping("/rota/protegida")
 *    public String protectedRouteMethod(
 *        Model model,
 *        @CookieValue(name = TOKEN_COOKIE_NAME, required = false) String idToken,
 *    ) {
 *        String authenticatedUid = tokenService.validateTokenAndGetUid(idToken);
 *        if (authenticatedUid == null) {
 *            // Token inválido! Por exemplo, redireciona...
 *            return "redirect:/home";
 *        } else {
 *            // Token válido! Retorna o uid do usuário...
 *            System.out.println(authenticatedUid);
 *        }
 *        // Restante do método da rota...
 *    } // routeMethod()
 *
 * Para uma rota pública, personalizada se estiver logado:
 *
 *    @getMappint("/rota/publica")
 *    public String publicRouteMethod(
 *        Model model,
 *        @CookieValue(name = TOKEN_COOKIE_NAME, required = false) String idToken
 *    ) {
 *        String authenticatedUid = tokenService.validateTokenAndGetUid(idToken);
 *        if (authenticatedUid != null) {
 *            // Usuário logado: Personaliza a experiência
 *            model.addAttribute("isUserAuthenticated", true);
 *            model.addAttribute("authenticatedUid", authenticatedUid);
 *            model.addAttribute("message", "Você está logado. Veja seus Pads privados e os públicos.");
 *        } else {
 *            // Usuário não logado: Exibe apenas o conteúdo público
 *            model.addAttribute("isUserAuthenticated", false);
 *            model.addAttribute("message", "Acesso anônimo. Apenas Pads públicos visíveis.");
 *         }
 *    }
 *
 */
@Service
public class FirebaseTokenService {

    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * Tenta extrair e validar o ID Token do cabeçalho de autorização.
     * * @param authorizationHeader O valor do cabeçalho "Authorization" (ex: "Bearer <token>").
     * @return O UID do usuário autenticado se o token for válido; null caso contrário.
     */
    public String getAuthenticatedUid(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            // Token ausente ou mal formatado.
            return null;
        }

        // Extrai o token, pulando o prefixo "Bearer "
        String idToken = authorizationHeader.substring(BEARER_PREFIX.length());

        try {
            // O Firebase Admin SDK verifica a assinatura, validade e integridade do token.
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);

            // Retorna o UID se a validação for bem-sucedida.
            return decodedToken.getUid();
        } catch (Exception e) {
            // Captura qualquer exceção do Firebase (token expirado, inválido, etc.).
            // Para rotas renderizadas (Freemarker), tratamos isso como um usuário deslogado.
            System.err.println("Falha na validação do Firebase Token: " + e.getMessage());
            // Retorna null para sinalizar falha na autenticação.
            return null;
        }
    }
}