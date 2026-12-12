package pe.techstore.security;

import pe.techstore.model.Enums.Role;

/** Usuario autenticado extraído del token JWT. */
public record AuthUser(Long id, String email, Role role) {}
