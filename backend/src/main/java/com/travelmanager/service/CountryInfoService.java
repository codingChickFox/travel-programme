package com.travelmanager.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class CountryInfoService {

    private static final String RESTCOUNTRIES_API_URL = "https://restcountries.com/v3.1";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public CountryInfoService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Fetches country information including currency and official language.
     * Returns a CountryInfo object with the data, or null if not found.
     */
    public CountryInfo getCountryInfo(String countryName) {
        if (countryName == null || countryName.trim().isEmpty()) {
            return null;
        }

        try {
            String encodedCountry = URLEncoder.encode(countryName, StandardCharsets.UTF_8);
            String url = String.format("%s/name/%s?fields=name,currencies,languages", 
                RESTCOUNTRIES_API_URL, encodedCountry);

            String response = restTemplate.getForObject(url, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);

            if (jsonNode.isArray() && jsonNode.size() > 0) {
                JsonNode country = jsonNode.get(0);
                
                // Extract currency
                String currency = extractCurrency(country);
                
                // Extract official language
                String language = extractLanguage(country);
                
                return new CountryInfo(currency, language);
            }
        } catch (HttpClientErrorException e) {
            System.err.println("Error fetching country info: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error parsing country response: " + e.getMessage());
        }

        return null;
    }

    private String extractCurrency(JsonNode country) {
        try {
            JsonNode currencies = country.get("currencies");
            if (currencies != null && currencies.isObject()) {
                // Get the first currency
                JsonNode firstCurrency = currencies.properties().iterator().next().getValue();
                String name = firstCurrency.get("name").asText();
                String symbol = firstCurrency.has("symbol") ? firstCurrency.get("symbol").asText() : "";
                return symbol.isEmpty() ? name : name + " (" + symbol + ")";
            }
        } catch (Exception e) {
            System.err.println("Error extracting currency: " + e.getMessage());
        }
        return null;
    }

    private String extractLanguage(JsonNode country) {
        try {
            JsonNode languages = country.get("languages");
            if (languages != null && languages.isObject()) {
                // Get the first language
                return languages.properties().iterator().next().getValue().asText();
            }
        } catch (Exception e) {
            System.err.println("Error extracting language: " + e.getMessage());
        }
        return null;
    }

    public static class CountryInfo {
        private String currency;
        private String officialLanguage;

        public CountryInfo(String currency, String officialLanguage) {
            this.currency = currency;
            this.officialLanguage = officialLanguage;
        }

        public String getCurrency() {
            return currency;
        }

        public String getOfficialLanguage() {
            return officialLanguage;
        }
    }
}
