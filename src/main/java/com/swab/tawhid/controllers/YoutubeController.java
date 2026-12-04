package com.swab.tawhid.controllers;

import com.swab.tawhid.services.YoutubeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/youtube")
public class YoutubeController {

    private final YoutubeService youtubeService;

    public YoutubeController(YoutubeService youtubeService) {
        this.youtubeService = youtubeService;
    }

    @GetMapping("/playlist/{playlistId}")
    public ResponseEntity<String> getPlaylist(@PathVariable String playlistId) {
        String result = youtubeService.getPlaylistItems(playlistId);
        return ResponseEntity.ok(result);
    }
}