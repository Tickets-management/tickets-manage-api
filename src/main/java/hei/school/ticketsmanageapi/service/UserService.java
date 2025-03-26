package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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

    public Page<User> findUsersByEmail(String email, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepository.findByEmailContainingIgnoreCase(email, pageable);
    }

    @Transactional
    public void updateUser(Long id, String name, String email, String password) {
        userRepository.updateUserById(id, name, email, password);
    }

    @Transactional
    public void updateUserRole(Long id, String role) {
        userRepository.updateUserRole(id, role);
    }

    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

    public User saveUser(User user) {
        Optional<User> existingUserByEmail = userRepository.findByEmail(user.getEmail());

        if (existingUserByEmail.isPresent()) {
            throw new RuntimeException("The email is already being used by another user !");
        }

        Optional<User> existingUser = userRepository.findById(user.getIdUser());

        if (existingUser.isPresent()) {
            User updatedUser = existingUser.get();

            updatedUser.setName(user.getName());
            updatedUser.setEmail(user.getEmail());
            updatedUser.setPassword(user.getPassword());

            return userRepository.save(updatedUser);
        } else {
            return userRepository.save(user);
        }
    }

    public List<User> saveUsers(List<User> users) {
        return users.stream().map(user -> {
            Optional<User> existingUserByEmail = userRepository.findByEmail(user.getEmail());

            if (existingUserByEmail.isPresent()) {
                throw new RuntimeException("The email is already being used by another user !");
            }

            Optional<User> existingUser = userRepository.findById(user.getIdUser());

            if (existingUser.isPresent()) {
                User updatedUser = existingUser.get();

                updatedUser.setName(user.getName());
                updatedUser.setEmail(user.getEmail());
                updatedUser.setPassword(user.getPassword());

                return userRepository.save(updatedUser);
            } else {
                return userRepository.save(user);
            }
        }).collect(Collectors.toList());
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
