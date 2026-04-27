package com.cleaning.app;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class UploadService {
    private final AppProperties appProperties;
    private final S3Properties s3Properties;
    private final S3Client s3Client;

    public UploadService(AppProperties appProperties, S3Properties s3Properties, S3Client s3Client) {
        this.appProperties = appProperties;
        this.s3Properties = s3Properties;
        this.s3Client = s3Client;
    }

    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String original = file.getOriginalFilename() == null ? "photo" : file.getOriginalFilename();
        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            extension = original.substring(dot).toLowerCase(Locale.ROOT);
        }

        String fileName = UUID.randomUUID() + extension;
        if (s3Properties.configured()) {
            return storeInS3(file, fileName);
        }

        Path uploadDir = Path.of(appProperties.uploadDir());
        Files.createDirectories(uploadDir);

        Path destination = uploadDir.resolve(fileName);
        file.transferTo(destination);
        return "/uploads/" + fileName;
    }

    private String storeInS3(MultipartFile file, String fileName) throws IOException {
        String key = "cleaning-proof/" + fileName;
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(s3Properties.bucket())
                .key(key)
                .contentType(contentType)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

        String publicBaseUrl = s3Properties.normalizedPublicBaseUrl();
        if (!publicBaseUrl.isBlank()) {
            return publicBaseUrl + "/" + key;
        }
        return "/photos?key=" + URLEncoder.encode(key, StandardCharsets.UTF_8);
    }
}
