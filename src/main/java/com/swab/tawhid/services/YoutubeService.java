package com.swab.tawhid.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

@Service
public class YoutubeService {
    @Value("${YOUTUBE_API_KEY:valeur_vide}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getPlaylistItems(String playlistId) {
        String url = "https://www.googleapis.com/youtube/v3/playlistItems?part=snippet&maxResults=50&playlistId=" + playlistId + "&key=" + apiKey;

        try {
            // Utilisation de URI au lieu de String pour éviter le double encodage
            URI uri = URI.create(url);
            return restTemplate.getForObject(uri, String.class);
        } catch (Exception e) {
            // Log l'erreur pour qu'elle apparaisse dans Railway
            System.err.println("ERREUR API YOUTUBE : " + e.getMessage());
            throw new RuntimeException("Impossible de contacter l'API YouTube", e);
        }
    }
}