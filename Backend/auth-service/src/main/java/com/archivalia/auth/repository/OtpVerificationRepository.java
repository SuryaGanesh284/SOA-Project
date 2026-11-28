package com.archivalia.auth.repository;

import com.archivalia.auth.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findTopByEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    void deleteByExpiresAtBefore(LocalDateTime now);
}
