package com.aibughunter.service;

import com.aibughunter.dto.ProjectUploadResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class ProjectService {

    private static final Path PROJECT_ROOT = Paths.get(System.getProperty("java.io.tmpdir"), "ai-bug-hunter");

    public ProjectUploadResponse uploadProject(MultipartFile file) throws IOException {

        validateFile(file);

        Files.createDirectories(PROJECT_ROOT);

        String projectId = UUID.randomUUID().toString();

        Path projectDirectory = PROJECT_ROOT.resolve(projectId);

        Files.createDirectories(projectDirectory);

        extractZip(file, projectDirectory);

        List<String> structure = getProjectStructure(projectDirectory);

        String projectName = removeZipExtension(file.getOriginalFilename());

        return new ProjectUploadResponse(projectId, projectName, structure);
    }

    private void validateFile(MultipartFile file) {

        if(file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Project ZIP cannot be empty.");
        }

        String filename = file.getOriginalFilename();

        if(filename == null || ! filename.toLowerCase().endsWith(".zip")) {

            throw new IllegalArgumentException("Only ZIP files are supported.");
        }
    }

    private void extractZip(MultipartFile file, Path destination) throws IOException {

        try(InputStream inputStream = file.getInputStream(); ZipInputStream zipInputStream = new ZipInputStream(
                inputStream)) {

            ZipEntry entry;

            while((entry = zipInputStream.getNextEntry()) != null) {

                Path targetPath = destination.resolve(entry.getName()).normalize();

                /*
                 * Prevent ZIP Slip attack.
                 */
                if(! targetPath.startsWith(destination)) {
                    throw new IOException("Invalid ZIP entry: " + entry.getName());
                }

                if(entry.isDirectory()) {

                    Files.createDirectories(targetPath);

                } else {

                    Path parent = targetPath.getParent();

                    if(parent != null) {
                        Files.createDirectories(parent);
                    }

                    Files.copy(zipInputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }

                zipInputStream.closeEntry();
            }
        }
    }

    private List<String> getProjectStructure(Path projectDirectory) throws IOException {

        List<String> structure = new ArrayList<>();

        try(var paths = Files.walk(projectDirectory)) {

            paths.filter(path -> ! path.equals(projectDirectory))
                 .filter(path -> ! isIgnoredPath(projectDirectory.relativize(path)))
                 .forEach(path -> {

                     Path relative = projectDirectory.relativize(path);

                     structure.add(relative.toString());
                 });
        }

        return structure;
    }

    private String removeZipExtension(String filename) {

        if(filename == null) {
            return "unknown-project";
        }

        return filename.replaceFirst("(?i)\\.zip$", "");
    }

    private boolean isIgnoredPath(Path relativePath) {

        for(Path part : relativePath) {

            String name = part.toString();

            if(name.equals(".git") || name.equals(".idea") || name.equals("target") || name.equals(
                    "node_modules") || name.equals(".DS_Store") || name.equals("__MACOSX") || name.startsWith("._")) {

                return true;
            }
        }

        return false;
    }

    public Path getProjectDirectory(String projectId) {

        Path projectDirectory = PROJECT_ROOT.resolve(projectId).normalize();

        if(! projectDirectory.startsWith(PROJECT_ROOT)) {
            throw new IllegalArgumentException("Invalid project ID.");
        }

        if(! Files.exists(projectDirectory)) {
            throw new IllegalArgumentException("Project not found.");
        }

        return projectDirectory;
    }
}
