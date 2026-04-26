package com.carpool.app.matching;

import com.carpool.app.ride.RideRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MatchingService {

  public List<RideRequest> compatibleForCarpool(RideRequest incoming, List<RideRequest> pool) {
    return pool.stream()
      .filter(r -> !r.getId().equals(incoming.getId()))
      .filter(r -> sameDirection(incoming, r) >= 0.80)
      .filter(r -> detourOk(incoming, r, 0.15))
      .limit(3) // incoming + 3 = 4 max
      .collect(Collectors.toList());
  }

  private double sameDirection(RideRequest a, RideRequest b) {
    double ax = a.getDropLat() - a.getPickupLat();
    double ay = a.getDropLng() - a.getPickupLng();
    double bx = b.getDropLat() - b.getPickupLat();
    double by = b.getDropLng() - b.getPickupLng();

    double dot = ax * bx + ay * by;
    double ma = Math.sqrt(ax * ax + ay * ay);
    double mb = Math.sqrt(bx * bx + by * by);
    if (ma == 0 || mb == 0) return 0;
    return dot / (ma * mb);
  }

  private boolean detourOk(RideRequest a, RideRequest b, double maxExtraRatio) {
    double aDirect = haversine(a.getPickupLat(), a.getPickupLng(), a.getDropLat(), a.getDropLng());
    double bDirect = haversine(b.getPickupLat(), b.getPickupLng(), b.getDropLat(), b.getDropLng());

    double sharedApprox =
      haversine(a.getPickupLat(), a.getPickupLng(), b.getPickupLat(), b.getPickupLng()) +
      haversine(b.getPickupLat(), b.getPickupLng(), a.getDropLat(), a.getDropLng()) +
      haversine(a.getDropLat(), a.getDropLng(), b.getDropLat(), b.getDropLng());

    return sharedApprox <= (aDirect + bDirect) * (1 + maxExtraRatio);
  }

  private double haversine(double lat1, double lon1, double lat2, double lon2) {
    final double R = 6371.0;
    double dLat = Math.toRadians(lat2 - lat1);
    double dLon = Math.toRadians(lon2 - lon1);
    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
      + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
      * Math.sin(dLon / 2) * Math.sin(dLon / 2);
    return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }
}