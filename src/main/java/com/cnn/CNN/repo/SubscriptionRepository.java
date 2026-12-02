package com.cnn.CNN.repo;

import com.cnn.CNN.entity.SubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    Optional<SubscriptionEntity> findByEmail(String email);

    List<SubscriptionEntity> findByActiveTrue();

    long countByActive(boolean active);

}
