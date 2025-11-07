package com.arasmo.carrentalsales.carrentalsale_service.service;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;

    @Value("${cloud.aws.bucket.name}")
    private String bucketName;

    @Value("${cloud.aws.region.static:ap-south-1}")
    private String region;

    /**
     * Uploads a file to S3 in the structure:
     * hosters/{userId}/{documentType}/{timestamp_filename}
     *
     * @param file         - The uploaded file
     * @param userId       - The user ID
     * @param documentType - e.g., "aadhar_front", "aadhar_back", "pan_card", "profile_pic"
     * @return The public S3 URL of the uploaded file
     */
    public String uploadFile(MultipartFile file, Long userId, String folder) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

            // Create timestamped file name to avoid overwriting
    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    String filename = Instant.now().toEpochMilli() + "_" + Paths.get(file.getOriginalFilename()).getFileName();
    String key = String.format("hosters/%d/%s/%s", userId, folder, filename); // e.g. hosters/42/aadhar_front/123.jpg

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

            // Public URL of the uploaded file
            return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
        } catch (Exception e) {
            throw new IOException("Failed to upload file to S3: " + e.getMessage(), e);
        }
    }
}

//  .acl(ObjectCannedACL.PUBLIC_READ) // AWSv2 or set via bucket policy. For SDK v2/v3 different classes.
// Note: adjust acl usage for your SDK version. Keep credentials in secure config (env or AWS profile), not in properties.
