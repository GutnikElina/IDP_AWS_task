# AWS Local Setup

This repository contains an implementation for interacting with AWS services locally using LocalStack.

## Implemented Features
- **S3 Integration**: Configuration and setup for connecting to a local S3 instance via LocalStack (`S3Properties`).
- **Image Upload API**: A Spring Boot REST controller (`ImageController`) that allows uploading images.
- **Image Metadata Storage**: Functionality to extract and store image metadata using a database (`ImageMetadata`, `ImageMetadataRepository`, `ImageService`, `ImageServiceImpl`).
- **Error Handling**: A global exception handler (`GlobalExceptionHandler`) and custom exception (`ImageUploadException`) to manage upload failures gracefully.
- **Docker Compose**: A ready-to-use Docker compose setup to spin up LocalStack locally alongside related services.
