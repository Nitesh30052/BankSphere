package bank_application.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bank_application.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user during login
    Optional<User> findByUsername(String username);

    // Check duplicate username during registration
    boolean existsByUsername(String username);
}