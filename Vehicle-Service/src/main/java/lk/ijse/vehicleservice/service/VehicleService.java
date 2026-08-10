package lk.ijse.vehicleservice.service;

import lk.ijse.vehicleservice.dto.VehicleDTO;

import java.util.List;

public interface VehicleService {
    String saveVehicle(VehicleDTO dto);
    List<VehicleDTO> getAllVehicles();
    VehicleDTO getVehicleByNo(String vehicleNo);
    void updateVehicleByVehicleNo(VehicleDTO dto);
    void deleteVehicleByVehicleNo(String vehicleNo);

}

