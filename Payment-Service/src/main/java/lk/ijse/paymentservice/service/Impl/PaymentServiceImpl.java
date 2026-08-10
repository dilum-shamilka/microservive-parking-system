package lk.ijse.paymentservice.service.Impl;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import lk.ijse.parkingspaceservice.dto.ParkingReservationDTO;
import lk.ijse.parkingspaceservice.entity.ParkingReservation;
import lk.ijse.parkingspaceservice.entity.ParkingSpace;
import lk.ijse.parkingspaceservice.repo.ParkingReservationRepo;
import lk.ijse.parkingspaceservice.repo.ParkingSpaceRepo;
import lk.ijse.paymentservice.dto.MockCardDTO;
import lk.ijse.paymentservice.entity.Payment;
import lk.ijse.paymentservice.repo.PaymentRepo;
import lk.ijse.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PaymentRepo paymentRepo;

    @Override
    public String processPaymentByVehicleNo(String vehicleNo, MockCardDTO cardDTO) {
        if (!isValidCard(cardDTO)) {
            throw new RuntimeException("Invalid card details.");
        }

        // Step 1: Fetch active reservation from Parking Service
        String fetchUrl = "http://localhost:8080/parking-space-service/api/v1/parking/reservations/active/" + vehicleNo;
        ResponseEntity<ParkingReservationDTO> res = restTemplate.getForEntity(fetchUrl, ParkingReservationDTO.class);

        if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
            throw new RuntimeException("No active reservation found for vehicle: " + vehicleNo);
        }

        ParkingReservationDTO reservation = res.getBody();

        // Step 2: Trigger vehicle release (calls your @PutMapping)
        String releaseUrl = "http://localhost:8080/parking-space-service/api/v1/parking/spaces/release/" + vehicleNo;
        restTemplate.put(releaseUrl, null); // no request body needed

        // Step 3: Calculate parking fee based on startTime and now
        long hours = Math.max(Duration.between(reservation.getStartTime(), LocalDateTime.now()).toHours(), 1);
        double fee = hours * 200.0;

        // Step 4: Save payment
        Payment payment = Payment.builder()
                .paymentId(UUID.randomUUID().toString())
                .vehicleNo(vehicleNo)
                .reservationId(reservation.getReservationId())
                .amount(fee)
                .status("SUCCESS")
                .paidAt(LocalDateTime.now())
                .build();

        paymentRepo.save(payment);

        // Step 5: Generate PDF receipt
        generateReceiptPDF(payment, reservation);

        return "Payment successful. Rs. " + fee;
    }

    private boolean isValidCard(MockCardDTO dto) {
        return dto.getCardNumber().startsWith("4") && dto.getCvv().length() == 3;
    }

    private void generateReceiptPDF(Payment payment, ParkingReservationDTO reservation) {
        Document document = new Document();

        try {
            // Create receipts folder if it doesn't exist
            String folderPath = "receipts";
            File folder = new File(folderPath);
            if (!folder.exists()) {
                folder.mkdirs(); // create folder if missing
            }

            String fileName = folderPath + "/Receipt_" + payment.getPaymentId() + ".pdf";
            PdfWriter.getInstance(document, new FileOutputStream(fileName));

            document.open();
            document.add(new Paragraph("Smart Parking Payment Receipt"));
            document.add(new Paragraph("---------------------------------------------"));
            document.add(new Paragraph("Payment ID: " + payment.getPaymentId()));
            document.add(new Paragraph("Vehicle No: " + payment.getVehicleNo()));
            document.add(new Paragraph("Reservation ID: " + payment.getReservationId()));
            document.add(new Paragraph("Start Time: " + reservation.getStartTime()));
            document.add(new Paragraph("End Time: " + reservation.getEndTime()));
            document.add(new Paragraph("Total Paid: Rs. " + payment.getAmount()));
            document.add(new Paragraph("Status: " + payment.getStatus()));
            document.add(new Paragraph("Paid At: " + payment.getPaidAt()));
            document.add(new Paragraph("---------------------------------------------"));
            document.add(new Paragraph("Thank you for using Smart Parking System!"));

            document.close();
            System.out.println("PDF receipt generated: " + fileName);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to generate PDF: " + e.getMessage());
        }
    }


}

