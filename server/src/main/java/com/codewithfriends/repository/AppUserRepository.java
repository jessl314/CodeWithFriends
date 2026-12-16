package com.codewithfriends.repository;

import com.codewithfriends.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

// Spring uses the interface to read and write the table that the entity AppUser describes.
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {}