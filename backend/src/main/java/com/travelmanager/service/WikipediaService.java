package com.travelmanager.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class WikipediaService {

    private static final String WIKIPEDIA_API_URL = "https://en.wikipedia.org/w/api.php";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WikipediaService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Searches for a Wikipedia page for the given city and country.
     * Returns the full URL to the Wikipedia page if found, null otherwise.
     */
    public String findWikipediaLink(String city, String country) {
        if (city == null || city.trim().isEmpty()) {
            return null;
        }

        try {
            // Try searching with both city and country
            String searchTerm = country != null && !country.trim().isEmpty() 
                ? city + ", " + country 
                : city;
            
            String encodedSearch = URLEncoder.encode(searchTerm, StandardCharsets.UTF_8);
            String url = String.format(
                "%s?action=opensearch&search=%s&limit=1&namespace=0&format=json",
                WIKIPEDIA_API_URL,
                encodedSearch
            );

            String response = restTemplate.getForObject(url, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);

            // OpenSearch API returns: [searchTerm, [titles], [descriptions], [urls]]
            if (jsonNode.isArray() && jsonNode.size() > 3) {
                JsonNode urls = jsonNode.get(3);
                if (urls.isArray() && urls.size() > 0) {
                    return urls.get(0).asText();
                }
            }
        } catch (HttpClientErrorException e) {
            // Log but don't fail - Wikipedia link is optional
            System.err.println("Error fetching Wikipedia link: " + e.getMessage());
        } catch (Exception e) {
            // Log but don't fail - Wikipedia link is optional
            System.err.println("Error parsing Wikipedia response: " + e.getMessage());
        }

        return null;
    }
}
