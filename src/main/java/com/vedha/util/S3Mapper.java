package com.vedha.util;

import com.vedha.dto.FileDetails;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class S3Mapper {

    public FileDetails mapToFileDetails(S3Object s3Object) {

        return new FileDetails(s3Object.key(),
                s3Object.storageClassAsString(),
                s3Object.size(),
                LocalDateTime.ofInstant(s3Object.lastModified(), ZoneId.systemDefault()));
    }
}
