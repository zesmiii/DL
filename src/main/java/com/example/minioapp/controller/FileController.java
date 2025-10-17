package com.example.minioapp.controller;

import com.example.minioapp.entity.FileEntity;
import com.example.minioapp.service.FileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jdk.jfr.ContentType;
import lombok.RequiredArgsConstructor;

import java.awt.*;
import java.io.InputStream;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("files")
public class FileController {
    private final FileService fileService;
    @PostMapping (/"upload")
    public ResponceEntity<FileEntity> upload(@RequestParam("file") MultipartFile file) throws Exception{
        return ResponceEntity.ok(fileService.uploadFile(file));
    }

    @GetMapping("/list")
    public List<FileEntity> list() {
        return fileService.getAllFiles();
    }
    @GetMapping("/download/{fileName}")
    public ResponseEntity<byte[]> download(@PathVariable String fileName) throws Exception {
        try (InputStream inputStream = fileService.downloadFile(fileName)){
            byte[] bytes = inputStream.readAllBytes();

            String contentType = "application/octet-stream";
            FileEntity fileEntity = fileService.getFileByName(fileName);
            if(fileEntity != null && fileEntity.getContentType()!=null){
                contentType = fileEntity.getContentType();
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(bytes);
        }
    }
}