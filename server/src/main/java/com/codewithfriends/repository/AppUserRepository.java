package com.codewithfriends.repository;

import com.codewithfriends.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.Optional;

// Spring uses the interface to read and write the table that the entity AppUser describes. Spring will build a class at runtime with things like save, findById etc.
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmail(String email);
}