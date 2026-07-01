package org.example.service.impl;

import io.awspring.cloud.s3.ObjectMetadata;
import io.awspring.cloud.s3.S3Template;
import lombok.RequiredArgsConstructor;
import org.example.config.S3Properties;
import org.example.entity.ImageMetadata;
import org.example.exception.ImageUploadException;
import org.example.repository.ImageMetadataRepository;
import org.example.service.ImageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";
    private final S3Template s3Template;
    private final ImageMetadataRepository repository;
    private final S3Properties s3Properties;

    @Override
    @Transactional
    public ImageMetadata uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        String originalFilename = file.getOriginalFilename();
        String safeName = StringUtils.hasText(originalFilename) ? originalFilename : "file";
        String fileName = UUID.randomUUID() + "_" + StringUtils.cleanPath(safeName);
        String bucketName = s3Properties.bucketName();

        try {
            var metadata = ObjectMetadata.builder()
                    .contentType(resolveContentType(file))
                    .contentLength(file.getSize())
                    .build();

            var resource = s3Template.upload(bucketName, fileName, file.getInputStream(), metadata);

            ImageMetadata imageMetadata = new ImageMetadata();
            imageMetadata.setFileName(fileName);
            imageMetadata.setS3Url(resource.getURL().toString());
            imageMetadata.setSize(file.getSize());
            imageMetadata.setContentType(metadata.getContentType());

            return repository.save(imageMetadata);
        } catch (IOException ex) {
            throw new ImageUploadException("Failed to upload image", ex);
        } catch (RuntimeException ex) {
            cleanupUploadedObject(bucketName, fileName);
            throw ex;
        }
    }

    private String resolveContentType(MultipartFile file) {
        return StringUtils.hasText(file.getContentType()) ? file.getContentType() : DEFAULT_CONTENT_TYPE;
    }

    private void cleanupUploadedObject(String bucketName, String fileName) {
        try {
            s3Template.deleteObject(bucketName, fileName);
        } catch (RuntimeException ex) {
        }
    }
}
