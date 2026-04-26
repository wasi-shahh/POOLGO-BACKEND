package com.carpool.app.user;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicle")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Vehicle {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  @JoinColumn(name = "driver_id", unique = true)
  private AppUser driver;

  @Column(name = "plate_no", nullable = false, unique = true, length = 30)
  private String plateNo;

  @Column(nullable = false, length = 80)
  private String model;

  @Column(nullable = false)
  private Integer seats;
}