package com.vedha.controller;

import com.vedha.dto.FileDetailsResponse;
import com.vedha.service.S3UploadService;
import com.vedha.util.AccessType;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.concurrent.Callable;

@RestController
@RequestMapping("/v1/api/s3")
@RequiredArgsConstructor
public class S3UploadController {

    private final S3UploadService s3UploadService;

    @PostMapping(value = "upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Callable<ResponseEntity<Map<String, String>>> upload(@RequestParam("file") MultipartFile multipartFile,
                                                                @RequestParam(value = "accessType", defaultValue = "PUBLIC") AccessType accessType) {

        return () -> ResponseEntity.ok(s3UploadService.uploadFileToS3(multipartFile, accessType));
    }

    @GetMapping(value = "download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Callable<ResponseEntity<Resource>> download(@RequestParam String fileName) {

        return () -> ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=".concat(fileName))
                .body(s3UploadService.downloadFileS3(fileName));
    }

    @DeleteMapping(value = "/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Callable<ResponseEntity<Map<String, String>>> delete(@RequestParam String fileName) {

        return () -> ResponseEntity.ok().body(s3UploadService.deleteFileS3(fileName));
    }

    @GetMapping(value = "/listFiles", produces = MediaType.APPLICATION_JSON_VALUE)
    public Callable<ResponseEntity<FileDetailsResponse>> getAllFiles() {

        return () -> ResponseEntity.ok().body(s3UploadService.getAllFileS3());
    }
}
