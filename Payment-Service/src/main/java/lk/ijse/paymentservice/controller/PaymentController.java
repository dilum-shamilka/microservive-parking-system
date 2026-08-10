package lk.ijse.paymentservice.controller;

import lk.ijse.paymentservice.dto.MockCardDTO;
import lk.ijse.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // ✅ Process payment using vehicle number
    @PostMapping("/pay")
    public ResponseEntity<String> processPayment(
            @RequestParam String vehicleNo,
            @RequestBody MockCardDTO cardDTO
    ) {
        try {
            String message = paymentService.processPaymentByVehicleNo(vehicleNo, cardDTO);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Payment failed: " + e.getMessage());
        }
    }
}
