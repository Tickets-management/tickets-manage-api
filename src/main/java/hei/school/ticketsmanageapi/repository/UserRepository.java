package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.Role;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Page<User> findAll(Pageable pageable);

    Page<User> findByNameContainingIgnoreCase(String username, Pageable pageable);

    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    @Modifying
    @Transactional
    @Query("update User u set u.name = :name, u.email = :email, u.password = :password where u.idUser = :idUser")
    void updateUserById(Long idUser, String name, String email, String password);

    @Transactional
    @Modifying
    @Query("update User u set u.role = :role where u.idUser = :userId")
    void updateUserRole(@Param("userId") Long userId, @Param("role") Role role);

    @Query("select count(u) from User u")
    int getTotalUsers();
}
