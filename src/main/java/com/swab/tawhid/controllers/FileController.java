package com.swab.tawhid.controllers;

import com.swab.tawhid.entites.Audio;
import com.swab.tawhid.services.AudioService;
import com.swab.tawhid.services.FileService;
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
    private final FileService fileService;

    @PostMapping("/presign")
    public ResponseEntity<?> getUploadUrls(@RequestBody List<String> filenames) {
        try {
            List<String> urls = new ArrayList<>();
            for (String filename : filenames) {
                urls.add(fileService.generatePresignedUrl(filename));
            }
            return ResponseEntity.ok(urls);
        } catch (Exception e) {
            // 👇 On affiche l'erreur dans les logs Railway
            System.err.println("❌ ERREUR PRESIGN : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erreur: " + e.getMessage());
        }
    }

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

    public record AudioConfirmation(Long playlistId, String titre, String artiste, String filename) {}
}