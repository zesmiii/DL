package com.example.minioapp.service;

import com.example.minioapp.entity.FileEntity;
import com.example.minioapp.repository.FileRepository;
import io.minio.*;
import io.minio.errors.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {
    private final FileRepository repository;

    @Value("${minio.url}")
    private String minioUrl;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Value("${minio.bucket}")
    private String bucketName;

    private MinioClient minioClient;

    @PostConstruct
    public void init() throws Exception {
        minioClient = MinioClient.builder()
                .endpoint(minioUrl)
                .credentials(accessKey, secretKey)
                .build();

        boolean found = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
        );
        if (!found) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            System.out.println("✅ Created bucket: " + bucketName);
        }
    }

    public FileEntity uploadFile(MultipartFile file) throws Exception {
        String fileName = file.getOriginalFilename();

        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
        }

        String fileUrl = minioUrl + "/" + bucketName + "/" + fileName;

        FileEntity saved = repository.save(FileEntity.builder()
                .fileName(fileName)
                .fileUrl(fileUrl)
                .contentType(file.getContentType())
                .size(file.getSize())
                .build());

        return saved;
    }

    public List<FileEntity> getAllFiles() {
        return repository.findAll();
    }

    public InputStream downloadFile(String fileName) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .build()
        );
    }

    public FileEntity getFileByName(String fileName) {
        return repository.findByFileName(fileName).orElse(null);
    }
}
