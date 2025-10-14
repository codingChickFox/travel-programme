package com.travelmanager.integration;

import com.travelmanager.config.TestSecurityConfig;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import com.travelmanager.repository.TravelGroupRepository;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test to verify that personal data is encrypted in the database
 * and decrypted properly when retrieved through JPA.
 */
@SpringBootTest
@Import({TestSecurityConfig.class, com.travelmanager.config.TestAuthorizationConfig.class})
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "encryption.secret.key=testEncryptionKeyForIntegrationTest",
    "spring.profiles.active=test"
})
@Transactional
class TravelerEncryptionIntegrationTest {

    @Autowired
    private TravelerRepository travelerRepository;

    @Autowired
    private TravelRepository travelRepository;

    @Autowired
    private TravelGroupRepository travelGroupRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void testPersonalDataIsEncryptedInDatabase() {
        // Given: Create a travel group and travel
        TravelGroup group = new TravelGroup();
        group.setName("Test Group");
        group.setDescription("Test Description");
        group = travelGroupRepository.save(group);

        Travel travel = new Travel();
        travel.setName("Test Travel");
        travel.setCountry("France");
        travel.setCity("Paris");
        travel.setStartDate(LocalDate.now());
        travel.setEndDate(LocalDate.now().plusDays(7));
        travel = travelRepository.save(travel);

        // Given: Create a traveler with sensitive data
        String originalEmail = "john.doe@example.com";
        String originalPhone = "+1-555-123-4567";
        String originalPassport = "AB1234567";
        String originalIdCard = "ID9876543";

        Traveler traveler = new Traveler();
        traveler.setFirstName("John");
        traveler.setLastName("Doe");
        traveler.setEmail(originalEmail);
        traveler.setPhone(originalPhone);
        traveler.setDateOfBirth(LocalDate.of(1990, 1, 1));
        traveler.setPassportNumber(originalPassport);
        traveler.setPassportExpiry(LocalDate.now().plusYears(5));
        traveler.setIdCardNumber(originalIdCard);
        traveler.setIdCardExpiry(LocalDate.now().plusYears(10));
        traveler.setTravel(travel);

        // When: Save the traveler
        Traveler savedTraveler = travelerRepository.save(traveler);
        Long travelerId = savedTraveler.getId();

        // Force flush to database
        travelerRepository.flush();

        // Then: Verify data is encrypted in the database
        String encryptedEmail = jdbcTemplate.queryForObject(
            "SELECT email FROM travelers WHERE id = ?", String.class, travelerId);
        String encryptedPhone = jdbcTemplate.queryForObject(
            "SELECT phone FROM travelers WHERE id = ?", String.class, travelerId);
        String encryptedPassport = jdbcTemplate.queryForObject(
            "SELECT passport_number FROM travelers WHERE id = ?", String.class, travelerId);
        String encryptedIdCard = jdbcTemplate.queryForObject(
            "SELECT id_card_number FROM travelers WHERE id = ?", String.class, travelerId);

        // Verify data is encrypted (different from original)
        assertNotNull(encryptedEmail);
        assertNotEquals(originalEmail, encryptedEmail, "Email should be encrypted in database");
        
        assertNotNull(encryptedPhone);
        assertNotEquals(originalPhone, encryptedPhone, "Phone should be encrypted in database");
        
        assertNotNull(encryptedPassport);
        assertNotEquals(originalPassport, encryptedPassport, "Passport should be encrypted in database");
        
        assertNotNull(encryptedIdCard);
        assertNotEquals(originalIdCard, encryptedIdCard, "ID card should be encrypted in database");

        // When: Retrieve the traveler through JPA
        Traveler retrievedTraveler = travelerRepository.findById(travelerId).orElseThrow();

        // Then: Verify data is decrypted correctly
        assertEquals(originalEmail, retrievedTraveler.getEmail(), "Email should be decrypted");
        assertEquals(originalPhone, retrievedTraveler.getPhone(), "Phone should be decrypted");
        assertEquals(originalPassport, retrievedTraveler.getPassportNumber(), "Passport should be decrypted");
        assertEquals(originalIdCard, retrievedTraveler.getIdCardNumber(), "ID card should be decrypted");

        // Verify non-sensitive data is not encrypted
        assertEquals("John", retrievedTraveler.getFirstName());
        assertEquals("Doe", retrievedTraveler.getLastName());
    }

    @Test
    void testMultipleTravelersHaveDifferentEncryptedValues() {
        // Given: Create travel group and travel
        TravelGroup group = new TravelGroup();
        group.setName("Test Group");
        group = travelGroupRepository.save(group);

        Travel travel = new Travel();
        travel.setName("Test Travel");
        travel.setCountry("France");
        travel.setCity("Paris");
        travel.setStartDate(LocalDate.now());
        travel.setEndDate(LocalDate.now().plusDays(7));
        travel = travelRepository.save(travel);

        // Given: Create two travelers with the same email
        String sameEmail = "same@example.com";

        Traveler traveler1 = new Traveler();
        traveler1.setFirstName("Alice");
        traveler1.setLastName("Smith");
        traveler1.setEmail(sameEmail);
        traveler1.setTravel(travel);
        traveler1 = travelerRepository.save(traveler1);

        Traveler traveler2 = new Traveler();
        traveler2.setFirstName("Bob");
        traveler2.setLastName("Jones");
        traveler2.setEmail(sameEmail);
        traveler2.setTravel(travel);
        traveler2 = travelerRepository.save(traveler2);

        travelerRepository.flush();

        // When: Query encrypted values from database
        String encryptedEmail1 = jdbcTemplate.queryForObject(
            "SELECT email FROM travelers WHERE id = ?", String.class, traveler1.getId());
        String encryptedEmail2 = jdbcTemplate.queryForObject(
            "SELECT email FROM travelers WHERE id = ?", String.class, traveler2.getId());

        // Then: Encrypted values should be different (due to random salt/IV)
        assertNotEquals(encryptedEmail1, encryptedEmail2, 
            "Same plaintext should produce different encrypted values due to random salt/IV");

        // But both should decrypt to the same value
        Traveler retrieved1 = travelerRepository.findById(traveler1.getId()).orElseThrow();
        Traveler retrieved2 = travelerRepository.findById(traveler2.getId()).orElseThrow();
        
        assertEquals(sameEmail, retrieved1.getEmail());
        assertEquals(sameEmail, retrieved2.getEmail());
    }
}
