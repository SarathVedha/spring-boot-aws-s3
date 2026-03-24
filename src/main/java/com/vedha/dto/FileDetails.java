package com.vedha.dto;

import java.time.LocalDateTime;

public record FileDetails(String fileName, String storageClass, Long fileSize, LocalDateTime lastModified) {
}
