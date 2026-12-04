package com.swab.tawhid.services;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;
import java.time.Duration;
import java.util.UUID;

@Service
public class FileService {

    private final S3Client s3Client;

    @Value("${R2_BUCKET_NAME}")
    private String bucketName;

    @Value("${R2_ENDPOINT}")
    private String endpoint;

    @Value("${R2_ACCESS_KEY}")
    private String accessKey;

    @Value("${R2_SECRET_KEY}")
    private String secretKey;

    private S3Presigner presigner;

    public FileService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    // 👇 On initialise le presigner APRES l'injection des @Value
    @PostConstruct
    public void init() {
        this.presigner = S3Presigner.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .build();
    }

    public String generatePresignedUrl(String originalFilename) {
        String uniqueKey = UUID.randomUUID().toString() + "_" + originalFilename;

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueKey)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .putObjectRequest(objectRequest)
                .build();

        return presigner.presignPutObject(presignRequest).url().toString();
    }
}