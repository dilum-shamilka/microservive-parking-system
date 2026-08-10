package lk.ijse.vehicleservice.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class VehicleDTO {
    private String vehicleId;
    private String vehicleNo;
    private String type;
    private String brand;
    private String model;
    private String driverEmail;
}

