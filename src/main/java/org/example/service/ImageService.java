package org.example.service;

import org.example.entity.ImageMetadata;
import org.springframework.web.multipart.MultipartFile;

public interface ImageService {
    ImageMetadata uploadImage(MultipartFile file);
}
