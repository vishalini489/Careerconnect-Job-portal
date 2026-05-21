package com.job.service;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileService {

    private final Path profileDir;
    private final Path resumeDir;

    public FileService(@Value("${file.picture-dir}") String profileDirectory,
                       @Value("${file.resume-dir}") String resumeDirectory) {
        this.profileDir = initDirectory(profileDirectory);
        this.resumeDir = initDirectory(resumeDirectory);
    }

    private Path initDirectory(String directory) {
        try {
            Path path = Paths.get(directory).toAbsolutePath().normalize();
            Files.createDirectories(path);
            return path;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create upload directory " + directory, ex);
        }
    }

    public String storeProfilePicture(MultipartFile file) {
        return storeFile(file, profileDir);
    }

    public String storeResume(MultipartFile file) {
        return storeFile(file, resumeDir);
    }

    public Resource loadProfilePicture(String filename) {
        return loadFile(profileDir, filename);
    }

    public Resource loadResume(String filename) {
        return loadFile(resumeDir, filename);
    }

    private String storeFile(MultipartFile file, Path directory) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is missing");
        }

        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String generatedName = UUID.randomUUID() + (extension.isBlank() ? "" : "." + extension);

        try {
            Path target = directory.resolve(generatedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return generatedName;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store file", ex);
        }
    }

    private Resource loadFile(Path directory, String filename) {
        if (filename == null || filename.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found");
        }

        try {
            Path file = directory.resolve(filename).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
        } catch (MalformedURLException ignored) {
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found");
    }
}
