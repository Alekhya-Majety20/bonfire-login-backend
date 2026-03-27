package com.example.userlogin.repository;

import com.example.userlogin.model.EmailOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {
    Optional<EmailOtp> findByEmailAndIsVerifiedFalseOrderByCreatedAtDesc(String email);

    @Transactional
    @Modifying
    void deleteByEmail(String email);

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Modifying
    @Query(value = "UPDATE email_otps e SET attempt_count = attempt_count + 1 WHERE id = :id", nativeQuery = true)
    void incrementAttemptCount(@Param("id") Long id);
}

