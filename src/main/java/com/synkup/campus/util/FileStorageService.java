package com.synkup.campus.util;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${file.upload.image.max-size}")
    private long maxImageSize;

    @Value("${file.upload.image.min-width}")
    private int minImageWidth;

    @Value("${file.upload.image.min-height}")
    private int minImageHeight;

    public String storeFile(MultipartFile file, String subDirectory) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Security: Prevent path traversal attacks
        Path basePath = Paths.get(uploadDir).normalize().toAbsolutePath();
        Path subDirPath = Paths.get(subDirectory).normalize();
        
        // Ensure subdirectory doesn't contain path traversal sequences
        if (subDirPath.toString().contains("..") || subDirPath.isAbsolute()) {
            throw new IllegalArgumentException("Invalid directory path");
        }
        
        Path uploadPath = basePath.resolve(subDirPath).normalize();
        
        // Ensure resolved path is still within base directory
        if (!uploadPath.startsWith(basePath)) {
            throw new IllegalArgumentException("Invalid directory path");
        }
        
        Files.createDirectories(uploadPath);

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : "";
        String filename = UUID.randomUUID().toString() + fileExtension;

        // Save file
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return subDirectory + "/" + filename;
    }

    public String storeImage(MultipartFile file, String subDirectory) throws IOException {
        validateImage(file);
        
        String storedPath = storeFile(file, subDirectory);
        
        // Optionally compress image
        try {
            compressImage(storedPath);
        } catch (Exception e) {
            log.warn("Failed to compress image: {}", e.getMessage());
        }
        
        return storedPath;
    }

    private void validateImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Campus identification photo is mandatory. Please upload an image.");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || 
            (!contentType.equals("image/jpeg") && 
             !contentType.equals("image/jpg") && 
             !contentType.equals("image/png") && 
             !contentType.equals("image/webp"))) {
            throw new IllegalArgumentException("Invalid file format. Please upload JPEG, PNG, or WebP images only.");
        }

        // Validate file size
        if (file.getSize() > maxImageSize) {
            throw new IllegalArgumentException(
                String.format("Image upload failed. File size exceeds %dMB limit. Please choose a smaller image.", 
                    maxImageSize / 1024 / 1024));
        }

        // Validate image dimensions
        try {
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new IllegalArgumentException("Invalid image format. Please upload JPEG, PNG, or WebP images only.");
            }
            if (image.getWidth() < minImageWidth || image.getHeight() < minImageHeight) {
                throw new IllegalArgumentException(
                    String.format("Image dimensions too small. Minimum resolution is %dx%d pixels.", 
                        minImageWidth, minImageHeight));
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid image file. Please ensure the file is a valid image.");
        }
    }

    private void compressImage(String filePath) throws IOException {
        Path fullPath = Paths.get(uploadDir, filePath);
        File imageFile = fullPath.toFile();
        
        Thumbnails.of(imageFile)
            .scale(1.0)
            .outputQuality(0.8)
            .toFile(imageFile);
    }

    /**
     * Store company logo - supports PNG, JPEG, SVG formats
     * SVG files are stored as-is without compression
     */
    public String storeCompanyLogo(MultipartFile file, String subDirectory) throws IOException {
        validateCompanyLogo(file);
        
        // For SVG files, store directly without compression
        String contentType = file.getContentType();
        if (contentType != null && contentType.equals("image/svg+xml")) {
            return storeFile(file, subDirectory);
        }
        
        // For raster images (PNG, JPEG), validate and compress
        String storedPath = storeFile(file, subDirectory);
        
        // Compress image
        try {
            compressImage(storedPath);
        } catch (Exception e) {
            log.warn("Failed to compress logo image: {}", e.getMessage());
        }
        
        return storedPath;
    }

    /**
     * Validate company logo file
     * Supports: PNG, JPEG, SVG
     * Max size: 5MB
     */
    private void validateCompanyLogo(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Logo file is empty. Please select a valid logo file.");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("Invalid file format. Please upload PNG, JPEG, or SVG logo files only.");
        }

        boolean isValidFormat = contentType.equals("image/jpeg") || 
                               contentType.equals("image/jpg") || 
                               contentType.equals("image/png") || 
                               contentType.equals("image/svg+xml");

        if (!isValidFormat) {
            throw new IllegalArgumentException(
                "Invalid file format. Please upload PNG, JPEG, or SVG logo files only.");
        }

        // Validate file size (5MB max)
        long maxLogoSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxLogoSize) {
            throw new IllegalArgumentException(
                "Logo file size exceeds 5MB limit. Please choose a smaller logo file.");
        }

        // Validate image dimensions for raster images only (not SVG)
        if (!contentType.equals("image/svg+xml")) {
            try {
                java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(file.getInputStream());
                if (image == null) {
                    throw new IllegalArgumentException("Invalid image format. Could not read image data.");
                }
                // Logo can be smaller than regular images - minimum 100x100
                if (image.getWidth() < 100 || image.getHeight() < 100) {
                    throw new IllegalArgumentException(
                        "Logo dimensions too small. Minimum resolution is 100x100 pixels.");
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("Invalid image file. Please ensure the file is a valid image.");
            }
        }
    }

    public boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(uploadDir, filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("Error deleting file: {}", filePath, e);
            return false;
        }
    }

    public Path getFilePath(String filePath) {
        return Paths.get(uploadDir, filePath);
    }
}

