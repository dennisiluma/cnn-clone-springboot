package com.cnn.CNN.repo;

import com.cnn.CNN.entity.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetTokenEntity, Long> {
    Optional<PasswordResetTokenEntity> findByEmail(String email);
    Optional<PasswordResetTokenEntity> findByCode(String code);

}
