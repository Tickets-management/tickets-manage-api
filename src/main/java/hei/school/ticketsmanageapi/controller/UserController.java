package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.dto.ErrorResponse;
import hei.school.ticketsmanageapi.model.LoginRequest;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.Role;
import hei.school.ticketsmanageapi.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    /** Profil de l'utilisateur connecté (identifié par l'e-mail contenu dans son jeton). */
    @GetMapping("/me")
    public ResponseEntity<User> getMe(Authentication authentication) {
        return userService.getUserEmail(authentication.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @GetMapping("/admin/paginate")
    public Page<User> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "idUser") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return userService.findAllUsers(page, size, sortBy, direction);
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.findUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Profil d'un utilisateur : uniquement le sien, sauf pour un administrateur. */
    @GetMapping("/user/{id}")
    public ResponseEntity<User> getMyProfil(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            boolean isOwnProfile = userService.getUserEmail(authentication.getName())
                    .map(user -> user.getIdUser().equals(id))
                    .orElse(false);
            if (!isOwnProfile) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        return userService.findUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/admin/search")
    public Page<User> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "idUser") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (name != null) return userService.findUsersByName(name, page, size, sortBy, direction);
        if (email != null) return userService.findUsersByEmail(email, page, size, sortBy, direction);

        return userService.findAllUsers(page, size, sortBy, direction);
    }

    @PostMapping("/save")
    public ResponseEntity<User> saveOrUpdateUser(@RequestBody User user) {
        User savedUser = userService.saveUser(user);
        return ResponseEntity.ok(savedUser);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<User>> saveOrUpdateUsers(@RequestBody List<User> users) {
        List<User> savedUsers = userService.saveUsers(users);
        return ResponseEntity.ok(savedUsers);
    }

    // admin
    @GetMapping("/admin/count/users")
    public ResponseEntity<Integer> getTotalUsers() {
        int totalUser = userService.fintTotalUser();
        return ResponseEntity.ok(totalUser);
    }

    // admin
    @PutMapping("/myAccount/{id}")
    public ResponseEntity<String> updateUser(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            Principal principal) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String connectedUserEmail = userDetails.getUsername();

        Optional<User> optionalUser = userService.getUserEmail(connectedUserEmail);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        User user = optionalUser.get();

        if (!user.getIdUser().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You're not authorized to update another account");
        }

        userService.updateUser(id, name, email, password);
        return ResponseEntity.ok("Update successfully");
    }

    @PutMapping("/admin/{userId}/role")
    public ResponseEntity<String> updateUserRole(@PathVariable Long userId,
                               @RequestParam Role role) {
        try {
            userService.updateUserRole(userId, role);
            return ResponseEntity.ok("Role updated !!!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error while updating role " + e.getMessage());
        }
    }

    @DeleteMapping("/admin/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    /**
     * Connexion : renvoie {@code {"token", "tokenType", "expiresIn", "role"}},
     * ou 401 si l'email ou le mot de passe est incorrect.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        return userService.login(loginRequest)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ErrorResponse("Invalid email or password")));
    }

    /** Inscription d'un utilisateur (rôle USER) : 201, 409 si l'email existe déjà, 400 si un champ manque. */
    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody User user) {
        userService.createUser(user);
        return new ResponseEntity<>("User created with success", HttpStatus.CREATED);
    }
}
