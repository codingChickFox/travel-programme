package com.travelmanager.entity;

import com.travelmanager.converter.EncryptedStringConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "travelers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Traveler {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(nullable = false)
    @Convert(converter = EncryptedStringConverter.class)
    private String email;
    
    @Convert(converter = EncryptedStringConverter.class)
    private String phone;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Column(name = "passport_number")
    @Convert(converter = EncryptedStringConverter.class)
    private String passportNumber;
    
    @Column(name = "passport_expiry")
    private LocalDate passportExpiry;
    
    @Column(name = "id_card_number")
    @Convert(converter = EncryptedStringConverter.class)
    private String idCardNumber;
    
    @Column(name = "id_card_expiry")
    private LocalDate idCardExpiry;
    
    @Column(name = "driving_license_number")
    @Convert(converter = EncryptedStringConverter.class)
    private String drivingLicenseNumber;
    
    @Column(name = "driving_license_expiry")
    private LocalDate drivingLicenseExpiry;
    
    @ManyToOne
    @JoinColumn(name = "travel_id")
    private Travel travel;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "traveler_groups",
        joinColumns = @JoinColumn(name = "traveler_id"),
        inverseJoinColumns = @JoinColumn(name = "travel_group_id")
    )
    private Set<TravelGroup> groups = new HashSet<>();
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(nullable = false)
    private Boolean deleted = false;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
