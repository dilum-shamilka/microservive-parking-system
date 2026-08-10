package lk.ijse.vehicleservice.service.Impl;

import lk.ijse.userservice.dto.UserDTO;
import lk.ijse.vehicleservice.dto.VehicleDTO;
import lk.ijse.vehicleservice.entity.Vehicle;
import lk.ijse.vehicleservice.repo.VehicleRepo;
import lk.ijse.vehicleservice.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepo repo;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public String saveVehicle(VehicleDTO dto) {
        String url = "http://localhost:8080/user-service/api/v1/users/findByEmail/" + dto.getDriverEmail();
        System.out.println("Calling User Service URL: " + url);

        try {
            ResponseEntity<UserDTO> res = restTemplate.getForEntity(url, UserDTO.class);

            if (res.getStatusCode().is2xxSuccessful() && res.getBody() != null) {
                UserDTO user = res.getBody();
                System.out.println("User role: " + user.getRole());

                if (!"driver".equalsIgnoreCase(user.getRole())) {
                    throw new RuntimeException("User exists but is not a driver.");
                }

                // Check duplicate vehicleNo
                if (repo.findByVehicleNo(dto.getVehicleNo()).isPresent()) {
                    throw new RuntimeException("Vehicle with number '" + dto.getVehicleNo() + "' already exists.");
                }

                Vehicle vehicle = Vehicle.builder()
                        .vehicleNo(dto.getVehicleNo())
                        .type(dto.getType())
                        .brand(dto.getBrand())
                        .model(dto.getModel())
                        .driverEmail(dto.getDriverEmail())
                        .build();

                return repo.save(vehicle).getVehicleId();

            } else {
                throw new RuntimeException("Failed to fetch user info. Status: " + res.getStatusCode());
            }

        } catch (HttpClientErrorException.NotFound e) {
            throw new RuntimeException("Driver not found in User Service.");
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("User Service error: " + e.getStatusCode() + " - " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error: " + e.getMessage());
        }
    }


    @Override
    public List<VehicleDTO> getAllVehicles() {
        return repo.findAll().stream()
                .map(v -> new VehicleDTO(v.getVehicleId(), v.getVehicleNo(), v.getType(), v.getBrand(), v.getModel(), v.getDriverEmail()))
                .collect(Collectors.toList());
    }

    @Override
    public VehicleDTO getVehicleByNo(String vehicleNo) {
        return repo.findByVehicleNo(vehicleNo)
                .map(v -> new VehicleDTO(
                        v.getVehicleId(),
                        v.getVehicleNo(),
                        v.getType(),
                        v.getBrand(),
                        v.getModel(),
                        v.getDriverEmail()
                ))
                .orElse(null); // return null if not found
    }
    @Override
    public void updateVehicleByVehicleNo(VehicleDTO dto) {
        Vehicle vehicle = repo.findByVehicleNo(dto.getVehicleNo())
                .orElseThrow(() -> new RuntimeException("Vehicle not found with vehicleNo: " + dto.getVehicleNo()));

        vehicle.setBrand(dto.getBrand());
        vehicle.setModel(dto.getModel());
        vehicle.setType(dto.getType());
        vehicle.setDriverEmail(dto.getDriverEmail());

        repo.save(vehicle);
    }

    @Override
    public void deleteVehicleByVehicleNo(String vehicleNo) {
        Vehicle vehicle = repo.findByVehicleNo(vehicleNo)
                .orElseThrow(() -> new RuntimeException("Vehicle not found with vehicleNo: " + vehicleNo));

        repo.delete(vehicle);
    }

}

