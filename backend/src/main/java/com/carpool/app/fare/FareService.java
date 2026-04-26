package com.carpool.app.fare;

import com.carpool.app.ride.RideType;
import org.springframework.stereotype.Service;

@Service
public class FareService {
  private static final double BASE = 120.0;
  private static final double PER_KM = 38.0;
  private static final double CARPOOL_DISCOUNT = 0.15;

  public double riderFare(double km, RideType type, double surge) {
    double fare = BASE + (km * PER_KM * surge);
    if (type == RideType.CARPOOL) fare *= (1 - CARPOOL_DISCOUNT);
    return Math.max(80.0, fare);
  }
}