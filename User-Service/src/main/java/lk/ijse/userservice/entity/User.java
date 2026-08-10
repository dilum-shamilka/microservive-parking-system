package lk.ijse.userservice.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String userId;
    private String name;
    @Column(unique = true, nullable = false)
    private String email;
    private String password;
    private String role;
    private String contactNo;

    // Getters & Setters
}

