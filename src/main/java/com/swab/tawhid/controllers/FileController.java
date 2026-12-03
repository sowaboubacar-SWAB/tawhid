package com.swab.tawhid.controllers;

import com.swab.tawhid.entites.Audio;
import com.swab.tawhid.services.AudioService;
import com.swab.tawhid.services.FileService; // On importe le nouveau service
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final AudioService audioService;
    private final FileService fileService; // On utilise le nouveau FileService

    // 1. Route pour obtenir les URLs d'upload direct
    @PostMapping("/presign")
    public ResponseEntity<List<String>> getUploadUrls(@RequestBody List<String> filenames) {
        List<String> urls = new ArrayList<>();
        for (String filename : filenames) {
            // On appelle la méthode du nouveau FileService
            urls.add(fileService.generatePresignedUrl(filename));
        }
        return ResponseEntity.ok(urls);
    }

    // 2. Route pour confirmer l'upload
    @PostMapping("/confirm")
    public ResponseEntity<String> confirmUpload(@RequestBody List<AudioConfirmation> confirmations) {
        for (AudioConfirmation conf : confirmations) {
            Audio audio = new Audio();
            audio.setTitre(conf.titre());
            audio.setArtiste(conf.artiste());
            audio.setUrlFichier(conf.filename());
            audioService.addAudioToPlaylist(conf.playlistId(), audio);
        }
        return ResponseEntity.ok("Upload confirmé et audios enregistrés !");
    }

    // Record pour recevoir les infos de confirmation
    public record AudioConfirmation(Long playlistId, String titre, String artiste, String filename) {}
}