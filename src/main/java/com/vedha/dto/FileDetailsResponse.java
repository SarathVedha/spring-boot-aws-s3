package com.vedha.dto;

import java.util.List;

public record FileDetailsResponse(Integer totalFiles, List<FileDetails> fileDetailsList) {
}
