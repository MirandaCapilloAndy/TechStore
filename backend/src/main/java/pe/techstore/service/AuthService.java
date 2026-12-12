package pe.techstore.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.techstore.dto.Dtos.*;
import pe.techstore.error.ApiException;
import pe.techstore.model.Enums.Role;
import pe.techstore.model.User;
import pe.techstore.repository.UserRepository;
import pe.techstore.security.JwtService;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Este correo ya está registrado.");
        }
        User user = new User();
        user.setName(req.name().trim());
        user.setLastName(nullToEmpty(req.lastName()));
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(req.password()));
        user.setPhone(nullToEmpty(req.phone()));
        user.setCompany(nullToEmpty(req.company()));
        user.setRole(Role.CLIENT);
        users.save(user);
        return new AuthResponse(jwt.generate(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .filter(User::isActive)
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
        return new AuthResponse(jwt.generate(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public UserDto me(Long userId) {
        return users.findById(userId).map(AuthService::toDto)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sesión inválida."));
    }

    static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getName(), u.getLastName(), u.getEmail(),
                u.getPhone(), u.getCompany(), u.getRole());
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
