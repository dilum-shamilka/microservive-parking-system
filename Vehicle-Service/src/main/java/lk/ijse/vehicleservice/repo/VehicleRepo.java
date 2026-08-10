package lk.ijse.vehicleservice.repo;

import lk.ijse.vehicleservice.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleRepo extends JpaRepository<Vehicle, String> {
    boolean existsByVehicleNo(String vehicleNo);

    Optional<Vehicle> findByVehicleNo(String vehicleNo);

}

