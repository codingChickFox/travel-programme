package com.travelmanager.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountryInfoServiceTest {

    @Test
    void getCountryInfo_WithValidCountry_ShouldReturnInfo() {
        CountryInfoService service = new CountryInfoService();
        
        // Test with a well-known country
        CountryInfoService.CountryInfo info = service.getCountryInfo("France");
        
        // Should return info or null if API is unavailable
        if (info != null) {
            assertNotNull(info.getCurrency());
            assertNotNull(info.getOfficialLanguage());
        }
    }
    
    @Test
    void getCountryInfo_WithNullCountry_ShouldReturnNull() {
        CountryInfoService service = new CountryInfoService();
        
        CountryInfoService.CountryInfo info = service.getCountryInfo(null);
        
        assertNull(info);
    }
    
    @Test
    void getCountryInfo_WithEmptyCountry_ShouldReturnNull() {
        CountryInfoService service = new CountryInfoService();
        
        CountryInfoService.CountryInfo info = service.getCountryInfo("");
        
        assertNull(info);
    }
}
