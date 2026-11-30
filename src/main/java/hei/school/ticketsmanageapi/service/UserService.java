package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.dto.LoginResponse;
import hei.school.ticketsmanageapi.exception.EmailAlreadyUsedException;
import hei.school.ticketsmanageapi.model.LoginRequest;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.Role;
import hei.school.ticketsmanageapi.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UserService {
    /** Forme d'un hash BCrypt : $2a$, $2b$ ou $2y$, coût sur 2 chiffres, 53 caractères. */
    private static final Pattern BCRYPT_HASH = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<User> findAllUsers(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepository.findAll(pageable);
    }

    public Page<User> findUsersByName(String name, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Optional<User> getUserEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Page<User> findUsersByEmail(String email, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepository.findByEmailContainingIgnoreCase(email, pageable);
    }

    @Transactional
    public void updateUser(Long id, String name, String email, String password) {
        ensureEmailAvailable(email, id);
        userRepository.updateUserById(id, name, email, encode(password));
    }

    @Transactional
    public void updateUserRole(Long userId, Role role) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        try {
            userRepository.updateUserRole(userId, role);
        } catch (Exception e) {
            throw new RuntimeException("Error updating role" + e.getMessage(), e);
        }
    }

    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

    /** Crée un utilisateur, ou met à jour nom / email / mot de passe s'il existe déjà. */
    public User saveUser(User user) {
        ensureEmailAvailable(user.getEmail(), user.getIdUser());

        Optional<User> existingUser = user.getIdUser() == null
                ? Optional.empty()
                : userRepository.findById(user.getIdUser());

        if (existingUser.isPresent()) {
            User updatedUser = existingUser.get();
            updatedUser.setName(user.getName());
            updatedUser.setEmail(user.getEmail());
            // le mot de passe n'est plus renvoyé par l'API : absent = inchangé
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                updatedUser.setPassword(encode(user.getPassword()));
            }
            return userRepository.save(updatedUser);
        }

        user.setPassword(encode(user.getPassword()));
        return userRepository.save(user);
    }

    public List<User> saveUsers(List<User> users) {
        return users.stream().map(this::saveUser).toList();
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    /**
     * Vérifie l'email et le mot de passe, puis renvoie le jeton JWT et le rôle ; vide si les identifiants sont faux.
     * <p>
     * Les comptes créés avant le hachage des mots de passe (stockés en clair) sont migrés en BCrypt
     * à leur première connexion réussie.
     */
    @Transactional
    public Optional<LoginResponse> login(LoginRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return Optional.empty();
        }
        return userRepository.findByEmail(request.getEmail())
                .filter(user -> passwordMatches(request.getPassword(), user))
                .map(user -> new LoginResponse(
                        jwtService.generateToken(user),
                        "Bearer",
                        jwtService.getExpiration().toSeconds(),
                        user.getRole().name()));
    }

    public User createUser(User user) {
        ensureEmailAvailable(user.getEmail(), null);
        user.setIdUser(null);
        user.setRole(Role.USER);
        user.setPassword(encode(user.getPassword()));
        return userRepository.save(user);
    }

    public int fintTotalUser() {
        return userRepository.getTotalUsers();
    }

    private boolean passwordMatches(String rawPassword, User user) {
        String stored = user.getPassword();
        if (stored == null) {
            return false;
        }
        if (isBcryptHash(stored)) {
            return passwordEncoder.matches(rawPassword, stored);
        }
        // ancien compte avec mot de passe en clair : on compare puis on le hache
        if (stored.equals(rawPassword)) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
            return true;
        }
        return false;
    }

    private String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        return passwordEncoder.encode(rawPassword);
    }

    private static boolean isBcryptHash(String value) {
        return BCRYPT_HASH.matcher(value).matches();
    }

    private void ensureEmailAvailable(String email, Long currentUserId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        userRepository.findByEmail(email)
                .filter(other -> !Objects.equals(other.getIdUser(), currentUserId))
                .ifPresent(other -> {
                    throw new EmailAlreadyUsedException(email);
                });
    }
}
