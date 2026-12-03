package com.swab.tawhid.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.UUID;

@Service
public class FileService {

    private final S3Client s3Client;
    private final S3Presigner presigner;

    @Value("${R2_BUCKET_NAME}")
    private String bucketName;

    public FileService(S3Client s3Client) {
        this.s3Client = s3Client;
        // Le presigner permet de générer des URLs temporaires pour uploader directement
        this.presigner = S3Presigner.builder()
                .s3Client(s3Client)
                .build();
    }

    // Génère une URL sécurisée pour que le Front-end puisse uploader un fichier
    public String generatePresignedUrl(String originalFilename) {
        // On génère un nom unique pour éviter d'écraser des fichiers
        String uniqueKey = UUID.randomUUID().toString() + "_" + originalFilename;

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueKey)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15)) // L'URL est valide 15 minutes
                .putObjectRequest(objectRequest)
                .build();

        return presigner.presignPutObject(presignRequest).url().toString();
    }
}