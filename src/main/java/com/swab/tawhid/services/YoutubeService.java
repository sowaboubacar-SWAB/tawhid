package com.swab.tawhid.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class YoutubeService {
    @Value("${YOUTUBE_API_KEY:valeur_vide}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getPlaylistItems(String playlistId) {
        String url = "https://www.googleapis.com/youtube/v3/playlistItems?part=snippet&maxResults=50&playlistId=" + playlistId + "&key=" + apiKey;
        return restTemplate.getForObject(url, String.class);
    }
}