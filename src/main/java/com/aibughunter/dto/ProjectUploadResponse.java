package com.aibughunter.dto;

import java.util.List;

public record ProjectUploadResponse(String projectId, String projectName, List<String> structure) {

}