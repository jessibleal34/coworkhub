package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByBooking_Id(Long bookingId);

    @Query("""
        SELECT p
        FROM Payment p
        JOIN FETCH p.booking b
        WHERE b.member.id = :memberId
        ORDER BY p.createdAt DESC
    """)
    List<Payment> findAllByMemberId(
        @Param("memberId") Long memberId
    );

    @Query("""
        SELECT COUNT(p)
        FROM Payment p
        WHERE p.booking.member.id = :memberId
    """)
    Long countPaymentsByMemberId(
        @Param("memberId") Long memberId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.booking.member.id = :memberId
    """)
    java.math.BigDecimal sumPaymentsByMemberId(
        @Param("memberId") Long memberId
    );
}
