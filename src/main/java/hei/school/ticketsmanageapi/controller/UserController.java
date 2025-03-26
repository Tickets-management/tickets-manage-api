package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/")
    public Page<User> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return userService.findAllUsers(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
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

    @PostMapping
    public ResponseEntity<User> saveOrUpdateUser(@RequestBody User user) {
        User savedUser = userService.saveUser(user);
        return ResponseEntity.ok(savedUser);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<User>> saveOrUpdateUsers(@RequestBody List<User> users) {
        List<User> savedUsers = userService.saveUsers(users);
        return ResponseEntity.ok(savedUsers);
    }

    @PutMapping("/{id}")
    public void updateUser(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {
        userService.updateUser(id, name, email, password);
    }

    @PutMapping("/admin/{id}/role")
    public void updateUserRole(@PathVariable Long userId,
                               @RequestParam String role) {
        userService.updateUserRole(userId, role);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
