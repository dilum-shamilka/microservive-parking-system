package lk.ijse.vehicleservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String vehicleId;

    @Column(nullable = false, unique = true)
    private String vehicleNo;

    private String type;
    private String brand;
    private String model;

    @Column(nullable = false)
    private String driverEmail; // Email of the driver user
}

