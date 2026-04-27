package com.cleaning.app;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;

@Controller
public class PhotoController {
    private final S3Properties s3Properties;
    private final S3Presigner s3Presigner;

    public PhotoController(S3Properties s3Properties, S3Presigner s3Presigner) {
        this.s3Properties = s3Properties;
        this.s3Presigner = s3Presigner;
    }

    @GetMapping("/photos")
    public RedirectView showPhoto(@RequestParam String key) {
        if (!s3Properties.configured()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        GetObjectRequest objectRequest = GetObjectRequest.builder()
                .bucket(s3Properties.bucket())
                .key(key)
                .build();
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .getObjectRequest(objectRequest)
                .build();

        return new RedirectView(s3Presigner.presignGetObject(presignRequest).url().toString());
    }
}
