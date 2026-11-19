package com.coworkhub.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

}
