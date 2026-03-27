package com.example.userlogin.repository;

import com.example.userlogin.enums.OtpType;
import com.example.userlogin.model.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findByIdentifierAndTypeAndIsVerifiedFalseOrderByCreatedAtDesc(
            String identifier, OtpType type
    );

    @Transactional
    @Modifying
    @Query("DELETE FROM Otp o WHERE o.identifier = :identifier AND o.type = :type")
    void deleteByIdentifierAndType(@Param("identifier") String identifier, @Param("type") OtpType type);

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Modifying
    @Query(value = "UPDATE all_otps e SET attempt_count = :attemptCount WHERE id = :id", nativeQuery = true)
    void incrementAttemptCount(@Param("id") Long id, @Param("attemptCount") Integer attemptCount);
}

