package org.example.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;
import org.example.config.S3Properties;
import org.example.entity.ImageMetadata;
import org.example.repository.ImageMetadataRepository;
import org.example.utils.ResourceTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

//component testing
@ExtendWith(MockitoExtension.class)
class ImageServiceImplTest {

    @Mock
    private S3Template s3Template;

    @Mock
    private ImageMetadataRepository repository;

    @Mock
    private S3Properties s3Properties;

    @InjectMocks
    private ImageServiceImpl imageService;

    @Test
    void uploadImage_ShouldReturnMetadata_WhenFileIsValid() throws Exception {
        when(s3Properties.bucketName()).thenReturn(TestData.BUCKET_NAME);

        S3Resource s3ResourceMock = mock(S3Resource.class);
        when(s3ResourceMock.getURL()).thenReturn(new URL(TestData.IMAGE_METADATA.getS3Url()));

        when(s3Template.upload(eq(TestData.BUCKET_NAME), anyString(), any(), any()))
                .thenReturn(s3ResourceMock);

        when(repository.save(any(ImageMetadata.class))).thenReturn(TestData.IMAGE_METADATA);

        MockMultipartFile file = new MockMultipartFile(
                "file", "test_image.png", "image/png", "test-data".getBytes()
        );

        var result = imageService.uploadImage(file);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(TestData.IMAGE_METADATA.getId(), result.getId()),
                () -> assertEquals(TestData.IMAGE_METADATA.getFileName(), result.getFileName()),
                () -> assertEquals(TestData.IMAGE_METADATA.getS3Url(), result.getS3Url())
        );
        verify(repository, times(1)).save(any(ImageMetadata.class));
    }

    @Test
    void uploadImage_ShouldThrowException_WhenFileIsEmpty() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", new byte[0]);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> imageService.uploadImage(emptyFile)
        );
        assertEquals("File must not be empty", exception.getMessage());
    }

    private static final class TestData {
        static final String BUCKET_NAME = "image-bucket";
        static final ImageMetadata IMAGE_METADATA;

        static {
            IMAGE_METADATA = ResourceTestUtils.loadResource(
                    "service/imageService/image_metadata.json",
                    new TypeReference<>() {}
            );
        }
    }
}