package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.model.LoginRequest;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.Role;
import hei.school.ticketsmanageapi.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:5173") // react Admin
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @GetMapping("/admin/paginate")
    public Page<User> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return userService.findAllUsers(page, size, sortBy, direction);
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.findUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<User> getMyProfil(@PathVariable Long id) {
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
            @RequestParam(defaultValue = "id") String sortBy,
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

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest loginRequest) {
        String token = userService.login(loginRequest);

        System.out.println(token);
        if (token != null) {
            return ResponseEntity.ok(token);
        } else {
            return ResponseEntity.status(HttpStatus.OK).body("Invalid username or password");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody User user) {
        try {
            userService.createUser(user);
            return new ResponseEntity<>("User created with success", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error on creating user", HttpStatus.OK);
        }
    }
}
