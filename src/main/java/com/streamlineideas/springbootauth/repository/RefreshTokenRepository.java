package com.streamlineideas.springbootauth.repository;

import com.streamlineideas.springbootauth.model.RefreshToken;
import com.streamlineideas.springbootauth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    int deleteByUser(User user);
    void deleteByToken(String token);
}
