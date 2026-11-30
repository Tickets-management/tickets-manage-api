package hei.school.ticketsmanageapi.dto;

/**
 * Réponse de {@code POST /users/login}.
 *
 * @param token     jeton JWT à envoyer dans l'en-tête {@code Authorization: Bearer <token>}
 * @param tokenType toujours {@code Bearer}
 * @param expiresIn durée de validité du jeton, en secondes
 * @param role      rôle de l'utilisateur ({@code ADMIN} ou {@code USER})
 */
public record LoginResponse(String token, String tokenType, long expiresIn, String role) {
}
