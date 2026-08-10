package lk.ijse.vehicleservice.controller;


import lk.ijse.vehicleservice.dto.VehicleDTO;
import lk.ijse.vehicleservice.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService service;

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody VehicleDTO dto) {
        try {
            String id = service.saveVehicle(dto);
            return ResponseEntity.ok("Vehicle saved with ID: " + id);
        } catch (RuntimeException e) {
            // Return 400 Bad Request with error message
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        } catch (Exception e) {
            // Return 500 Internal Server Error for other exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error: " + e.getMessage());
        }
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<VehicleDTO>> getAll() {
        return ResponseEntity.ok(service.getAllVehicles());
    }
    @PutMapping("/update/{vehicleNo}")
    public ResponseEntity<String> updateVehicle(@PathVariable String vehicleNo, @RequestBody VehicleDTO dto) {
        try {
            dto.setVehicleNo(vehicleNo); // ensure vehicleNo is set
            service.updateVehicleByVehicleNo(dto);
            return ResponseEntity.ok("Vehicle updated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Update failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{vehicleNo}")
    public ResponseEntity<String> deleteVehicle(@PathVariable String vehicleNo) {
        try {
            service.deleteVehicleByVehicleNo(vehicleNo);
            return ResponseEntity.ok("Vehicle deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Delete failed: " + e.getMessage());
        }
    }

    @GetMapping("/getVehicleByNo/{vehicleNo}")
    public ResponseEntity<?> getByVehicleNo(@PathVariable String vehicleNo) {
        VehicleDTO dto = service.getVehicleByNo(vehicleNo);
        if (dto != null) {
            return ResponseEntity.ok(dto);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vehicle with number '" + vehicleNo + "' not found");
        }
    }


}

