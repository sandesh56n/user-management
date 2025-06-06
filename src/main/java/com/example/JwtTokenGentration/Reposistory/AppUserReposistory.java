package com.example.JwtTokenGentration.Reposistory;

import com.example.JwtTokenGentration.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserReposistory extends JpaRepository<AppUser,Long> {
    Optional<AppUser> findByUsername(String userName);
    boolean existsByUsername(String username);
}
