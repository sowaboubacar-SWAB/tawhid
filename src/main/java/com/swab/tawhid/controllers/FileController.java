package com.swab.tawhid.controllers;

import com.swab.tawhid.entites.Audio;
import com.swab.tawhid.services.AudioService;
import com.swab.tawhid.services.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final AudioService audioService;
    private final FileService fileService;

    // 1. Route pour obtenir les URLs présignées (on la garde pour l'instant)
    @PostMapping("/presign")
    public ResponseEntity<?> getUploadUrls(@RequestBody List<String> filenames) {
        try {
            List<String> urls = new ArrayList<>();
            for (String filename : filenames) {
                urls.add(fileService.generatePresignedUrl(filename));
            }
            return ResponseEntity.ok(urls);
        } catch (Exception e) {
            System.err.println("❌ ERREUR PRESIGN : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erreur: " + e.getMessage());
        }
    }

    // 2. Route pour uploader les fichiers DIRECTEMENT via le backend (La solution !)
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFiles(
            @RequestParam("playlistId") Long playlistId,
            @RequestParam("titre") String titre,
            @RequestParam("artiste") String artiste,
            @RequestParam("files") List<MultipartFile> files) {

        try {
            for (MultipartFile file : files) {
                // 1. Envoyer le fichier à Cloudflare R2 via le backend
                String filename = fileService.uploadFileToR2(file);

                // 2. Enregistrer dans Supabase
                Audio audio = new Audio();
                audio.setTitre(titre.isEmpty() ? file.getOriginalFilename() : titre);
                audio.setArtiste(artiste.isEmpty() ? "Artiste inconnu" : artiste);
                audio.setUrlFichier(filename);
                audioService.addAudioToPlaylist(playlistId, audio);
            }
            return ResponseEntity.ok("Fichiers uploadés avec succès !");
        } catch (Exception e) {
            System.err.println("❌ ERREUR UPLOAD : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erreur : " + e.getMessage());
        }
    }

    // 3. Ancienne route de confirmation (on la garde, mais elle ne sera plus utilisée par le frontend)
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