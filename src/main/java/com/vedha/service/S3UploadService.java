package com.vedha.service;

import com.vedha.dto.FileDetailsResponse;
import com.vedha.util.AccessType;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface S3UploadService {

    Map<String, String> uploadFileToS3(MultipartFile multipartFile, AccessType accessType);

    InputStreamResource downloadFileS3(String fileName);

    Map<String, String> deleteFileS3(String fileName);

    FileDetailsResponse getAllFileS3();
}
