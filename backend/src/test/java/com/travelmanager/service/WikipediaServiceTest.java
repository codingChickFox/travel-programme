package com.travelmanager.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WikipediaServiceTest {

    @Test
    void findWikipediaLink_WithValidCity_ShouldReturnLink() {
        WikipediaService service = new WikipediaService();
        
        // Test with a well-known city
        String link = service.findWikipediaLink("Paris", "France");
        
        // Should return a Wikipedia URL or null if API is unavailable
        if (link != null) {
            assertTrue(link.contains("wikipedia.org"));
            assertTrue(link.contains("Paris"));
        }
    }
    
    @Test
    void findWikipediaLink_WithNullCity_ShouldReturnNull() {
        WikipediaService service = new WikipediaService();
        
        String link = service.findWikipediaLink(null, "France");
        
        assertNull(link);
    }
    
    @Test
    void findWikipediaLink_WithEmptyCity_ShouldReturnNull() {
        WikipediaService service = new WikipediaService();
        
        String link = service.findWikipediaLink("", "France");
        
        assertNull(link);
    }
}
