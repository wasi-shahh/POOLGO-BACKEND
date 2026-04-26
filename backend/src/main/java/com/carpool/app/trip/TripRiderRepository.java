package com.carpool.app.trip;

import com.carpool.app.user.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripRiderRepository extends JpaRepository<TripRider, Long> {
  List<TripRider> findByTrip(Trip trip);
  List<TripRider> findByPassengerOrderByIdDesc(AppUser passenger);
}
