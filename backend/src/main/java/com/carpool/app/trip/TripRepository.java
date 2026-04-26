package com.carpool.app.trip;

import com.carpool.app.user.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
  List<Trip> findByDriverOrderByCreatedAtDesc(AppUser driver);
}
