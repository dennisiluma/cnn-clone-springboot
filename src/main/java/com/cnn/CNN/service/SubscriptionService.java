package com.cnn.CNN.service;


import com.cnn.CNN.dto.SubscriptionDto;
import com.cnn.CNN.entity.SubscriptionEntity;
import com.cnn.CNN.exception.BadRequestException;
import com.cnn.CNN.exception.ResourceNotFoundException;
import com.cnn.CNN.repo.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {


    private final SubscriptionRepository subscriptionRepository;


    @Transactional
    public SubscriptionDto.Response subscribe(SubscriptionDto.SubscribeRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        Optional<SubscriptionEntity> existingSub = subscriptionRepository.findByEmail(email);

        if (existingSub.isPresent()) {
            SubscriptionEntity sub = existingSub.get();
            if (sub.isActive()) {
                throw new BadRequestException("This email is already subscribed to CNN News Alerts.");
            } else {
                // Reactivate subscription if they previously unsubscribed
                sub.setActive(true);
                return SubscriptionDto.Response.fromEntity(subscriptionRepository.save(sub));
            }
        }

        SubscriptionEntity newSub = SubscriptionEntity.builder()
                .email(email)
                .active(true)
                .build();

        return SubscriptionDto.Response.fromEntity(subscriptionRepository.save(newSub));
    }


    @Transactional
    public void unsubscribe(String email) {
        SubscriptionEntity sub = subscriptionRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for email: " + email));

        sub.setActive(false);
        subscriptionRepository.save(sub);
    }


    //Admin Only: Get all active subscribers
    public List<SubscriptionDto.Response> getAllActiveSubscribers() {
        return subscriptionRepository.findByActiveTrue()
                .stream()
                .map(SubscriptionDto.Response::fromEntity)
                .collect(Collectors.toList());
    }


}
