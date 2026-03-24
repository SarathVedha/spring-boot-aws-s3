package com.vedha.service.impl;

import com.vedha.config.S3Config;
import com.vedha.dto.FileDetails;
import com.vedha.dto.FileDetailsResponse;
import com.vedha.service.S3UploadService;
import com.vedha.util.AccessType;
import com.vedha.util.S3Mapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class S3UploadServiceImpl implements S3UploadService {

    private final S3Client s3Client;

    private final S3Config s3Config;

    private final S3Mapper s3Mapper;

    @SneakyThrows
    @Override
    public Map<String, String> uploadFileToS3(MultipartFile multipartFile, AccessType accessType) {

        if (accessType == AccessType.PUBLIC) {

            s3Client.putObject(builder -> builder
                            .bucket(s3Config.getS3BucketName())
                            .key(multipartFile.getOriginalFilename())
                            .metadata(Map.of("desc", "Spring Boot S3 Public"))
                            .acl(ObjectCannedACL.PUBLIC_READ),
                    RequestBody.fromInputStream(multipartFile.getInputStream(), multipartFile.getSize()));

            String url = s3Client.utilities().getUrl(builder -> builder
                            .bucket(s3Config.getS3BucketName())
                            .key(multipartFile.getOriginalFilename()))
                    .toExternalForm();

            return Map.of("message", "success", "mode", accessType.name(), "url", url);
        }

        s3Client.putObject(builder -> builder
                        .bucket(s3Config.getS3BucketName())
                        .key(multipartFile.getOriginalFilename())
                        .metadata(Map.of("desc", "Spring Boot S3 Private"))
                        .ifNoneMatch("*"),
                RequestBody.fromInputStream(multipartFile.getInputStream(), multipartFile.getSize()));

        return Map.of("message", "success", "mode", accessType.name());
    }

    @Override
    public InputStreamResource downloadFileS3(String fileName) {

        return new InputStreamResource(s3Client.getObject(builder -> builder.bucket(s3Config.getS3BucketName()).key(fileName), ResponseTransformer.toInputStream()));
    }

    @Override
    public Map<String, String> deleteFileS3(String fileName) {

        s3Client.deleteObject(builder -> builder
                .bucket(s3Config.getS3BucketName())
                .key(fileName));

        return Map.of("message", "success");
    }

    @Override
    public FileDetailsResponse getAllFileS3() {

        List<S3Object> contents = s3Client.listObjectsV2(builder -> builder
                .bucket(s3Config.getS3BucketName())).contents();

        List<FileDetails> list = contents.stream()
                .map(s3Mapper::mapToFileDetails)
                .toList();

        return new FileDetailsResponse(contents.size(), list);
    }
}
