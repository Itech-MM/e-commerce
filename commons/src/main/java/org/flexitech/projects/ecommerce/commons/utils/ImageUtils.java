package org.flexitech.projects.ecommerce.commons.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Comparator;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ImageUtils {

	@Value("${image.path}")
	private String imagePath;

	@Value("${image.context.path}")
	private String imageContextPath;

	@Value("${server.servlet.context-path}")
	private String applicationContextPath;

	private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");

	private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

	public String uploadImage(MultipartFile file, String entityType, Long entityId) throws IOException {
		validateImageFile(file);

		String originalFileName = file.getOriginalFilename();
		String fileExtension = getFileExtension(originalFileName);
		String uniqueFileName = generateUniqueFileName(fileExtension);

		String entityDirectory = entityType.toLowerCase() + "s"; // brands, products, etc.
		String uploadPath = Paths.get(imagePath, entityDirectory, entityId.toString()).toString();

		File directory = new File(uploadPath);
		if (!directory.exists()) {
			directory.mkdirs();
		}

		Path filePath = Paths.get(uploadPath, uniqueFileName);
		Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

		return Paths.get(imageContextPath, entityDirectory, entityId.toString(), uniqueFileName).toString()
				.replace("\\", "/");
	}

	public String uploadImage(File file, String entityType, Long entityId) throws IOException {
		validateImageFile(file);

		String fileExtension = getFileExtension(file.getName());
		String uniqueFileName = generateUniqueFileName(fileExtension);

		String entityDirectory = entityType.toLowerCase() + "s";
		String uploadPath = Paths.get(imagePath, entityDirectory, entityId.toString()).toString();

		File directory = new File(uploadPath);
		if (!directory.exists()) {
			directory.mkdirs();
		}

		Path destinationPath = Paths.get(uploadPath, uniqueFileName);
		Files.copy(file.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

		return Paths.get(imageContextPath, entityDirectory, entityId.toString(), uniqueFileName).toString()
				.replace("\\", "/");
	}

	public void deleteImage(String imageUrl) throws IOException {
		if (imageUrl == null || !imageUrl.startsWith(imageContextPath)) {
			return;
		}

		String relativePath = imageUrl.substring(imageContextPath.length());
		Path filePath = Paths.get(imagePath, relativePath);

		if (Files.exists(filePath)) {
			Files.delete(filePath);

			// Clean up empty directories
			deleteEmptyParentDirectories(filePath.getParent());
		}
	}

	public void deleteAllEntityImages(String entityType, Long entityId) throws IOException {
		String entityDirectory = entityType.toLowerCase() + "s";
		Path entityPath = Paths.get(imagePath, entityDirectory, entityId.toString());

		if (Files.exists(entityPath)) {
			Files.walk(entityPath).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
		}
	}

	public String updateImage(MultipartFile newFile, String oldImageUrl, String entityType, Long entityId)
			throws IOException {
		// Delete old image if exists
		if (oldImageUrl != null && !oldImageUrl.trim().isEmpty()) {
			deleteImage(oldImageUrl);
		}

		// Upload new image
		return uploadImage(newFile, entityType, entityId);
	}

	private void validateImageFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("File cannot be null or empty");
		}

		if (file.getSize() > MAX_FILE_SIZE) {
			throw new IllegalArgumentException("File size exceeds maximum limit of 5MB");
		}

		String contentType = file.getContentType();
		if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
			throw new IllegalArgumentException("Invalid image type. Allowed types: JPEG, PNG, GIF, WEBP");
		}
	}

	private void validateImageFile(File file) throws IOException {
		if (file == null || !file.exists()) {
			throw new IllegalArgumentException("File cannot be null or does not exist");
		}

		// Validate file size
		if (file.length() > MAX_FILE_SIZE) {
			throw new IllegalArgumentException("File size exceeds maximum limit of 5MB");
		}

		// Validate file type by probing content type
		String contentType = Files.probeContentType(file.toPath());
		if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
			throw new IllegalArgumentException("Invalid image type. Allowed types: JPEG, PNG, GIF, WEBP");
		}
	}

	private String getFileExtension(String fileName) {
		if (fileName == null || !fileName.contains(".")) {
			return ".jpg"; // default extension
		}
		return fileName.substring(fileName.lastIndexOf("."));
	}

	private String generateUniqueFileName(String fileExtension) {
		return UUID.randomUUID().toString() + fileExtension;
	}

	private void deleteEmptyParentDirectories(Path directory) throws IOException {
		while (directory != null && Files.exists(directory)) {
			try (Stream<Path> stream = Files.list(directory)) {
				if (stream.findAny().isPresent()) {
					break; // Directory not empty
				}
			}
			Files.delete(directory);
			directory = directory.getParent();

			// Stop if we reach the base image path
			if (directory != null && directory.toString().equals(imagePath)) {
				break;
			}
		}
	}

	// Utility method to get image URL
	public String getImageUrl(String relativePath) {
		if (relativePath == null || relativePath.trim().isEmpty()) {
			return null;
		}
		return applicationContextPath + relativePath;
	}
	
	public String copyImage(String sourceImageUrl, String targetEntityType, Long targetEntityId) throws IOException {

	    if (sourceImageUrl == null || sourceImageUrl.trim().isEmpty()) {
	        throw new IllegalArgumentException("Source image URL cannot be null or empty");
	    }

	    if (!sourceImageUrl.startsWith(imageContextPath)) {
	        throw new IllegalArgumentException("Invalid image URL: does not match image context path");
	    }

	    String relativePath = sourceImageUrl.substring(imageContextPath.length());
	    Path sourcePath = Paths.get(imagePath, relativePath);

	    if (!Files.exists(sourcePath)) {
	        throw new IOException("Source image does not exist: " + sourcePath);
	    }

	    String entityDirectory = targetEntityType.toLowerCase() + "s";
	    String targetDirectoryPath = Paths.get(imagePath, entityDirectory, targetEntityId.toString()).toString();

	    File targetDir = new File(targetDirectoryPath);
	    if (!targetDir.exists()) {
	        targetDir.mkdirs();
	    }

	    String fileExtension = getFileExtension(sourcePath.getFileName().toString());
	    String newFileName = generateUniqueFileName(fileExtension);

	    Path targetPath = Paths.get(targetDirectoryPath, newFileName);

	    Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);

	    return Paths.get(imageContextPath, entityDirectory, targetEntityId.toString(), newFileName)
	            .toString()
	            .replace("\\", "/");
	}
	
	public String uploadImageFromBase64(String base64Image, String entityType, Long entityId) throws IOException {
	    if (base64Image == null || base64Image.trim().isEmpty()) {
	        throw new IllegalArgumentException("Base64 image string cannot be null or empty");
	    }

	    // Parse base64 data (remove data URL prefix if present)
	    String[] parts = base64Image.split(",");
	    String imageData;
	    String contentType = null;

	    if (parts.length == 2) {
	        // Format: data:image/png;base64,<data>
	        String header = parts[0];
	        imageData = parts[1];
	        // Extract content type from header
	        if (header.contains("image/")) {
	            contentType = header.substring(header.indexOf("image/"), header.indexOf(";"));
	        }
	    } else {
	        // Assume raw base64 string
	        imageData = base64Image;
	    }

	    // Decode base64 to byte array
	    byte[] imageBytes;
	    try {
	        imageBytes = Base64.getDecoder().decode(imageData);
	    } catch (IllegalArgumentException e) {
	        throw new IllegalArgumentException("Invalid base64 encoding", e);
	    }

	    // Validate file size
	    if (imageBytes.length > MAX_FILE_SIZE) {
	        throw new IllegalArgumentException("File size exceeds maximum limit of 5MB");
	    }

	    // Determine file extension
	    String fileExtension;
	    if (contentType != null) {
	        switch (contentType) {
	            case "image/jpeg":
	                fileExtension = ".jpg";
	                break;
	            case "image/png":
	                fileExtension = ".png";
	                break;
	            case "image/gif":
	                fileExtension = ".gif";
	                break;
	            case "image/webp":
	                fileExtension = ".webp";
	                break;
	            default:
	                fileExtension = ".jpg"; // fallback
	        }
	    } else {
	        // Try to detect from magic bytes
	        fileExtension = detectExtensionFromBytes(imageBytes);
	    }

	    String uniqueFileName = generateUniqueFileName(fileExtension);

	    String entityDirectory = entityType.toLowerCase() + "s";
	    String uploadPath = Paths.get(imagePath, entityDirectory, entityId.toString()).toString();

	    File directory = new File(uploadPath);
	    if (!directory.exists()) {
	        directory.mkdirs();
	    }

	    Path filePath = Paths.get(uploadPath, uniqueFileName);
	    Files.write(filePath, imageBytes);

	    return Paths.get(imageContextPath, entityDirectory, entityId.toString(), uniqueFileName).toString()
	            .replace("\\", "/");
	}

	private String detectExtensionFromBytes(byte[] bytes) {
	    // Simple magic number detection for common image formats
	    if (bytes.length >= 2) {
	        if (bytes[0] == (byte) 0xFF && bytes[1] == (byte) 0xD8) {
	            return ".jpg"; // JPEG
	        }
	        if (bytes.length >= 4 && bytes[0] == (byte) 0x89 && bytes[1] == (byte) 0x50 && bytes[2] == (byte) 0x4E && bytes[3] == (byte) 0x47) {
	            return ".png"; // PNG
	        }
	        if (bytes[0] == (byte) 0x47 && bytes[1] == (byte) 0x49 && bytes[2] == (byte) 0x46) {
	            return ".gif"; // GIF
	        }
	        if (bytes.length >= 4 && bytes[0] == (byte) 0x52 && bytes[1] == (byte) 0x49 && bytes[2] == (byte) 0x46 && bytes[3] == (byte) 0x46) {
	            return ".webp"; // WebP (RIFF header)
	        }
	    }
	    return ".jpg"; // default
	}

}