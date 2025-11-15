package org.flexitech.projects.ecommerce.services.commons;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.flexitech.projects.ecommerce.commons.image.ZipExtractionResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ZipFileProcessingService {

    @Value("${image.zip.upload.path}")
    private String zipFileUploadPath;

    public ZipExtractionResult extractZipFile(MultipartFile zipFile) {
        ZipExtractionResult result = new ZipExtractionResult();
        if(zipFile == null || zipFile.isEmpty()) {
        	return result;
        }
        try {
            Path tempDir = createTempDirectory();
            result.setExtractionPath(tempDir.toString());

            try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
                ZipEntry zipEntry;

                while ((zipEntry = zis.getNextEntry()) != null) {
                    Path filePath = tempDir.resolve(zipEntry.getName());

                    if (zipEntry.isDirectory()) {
                        Files.createDirectories(filePath);
                    } else {
                        Files.createDirectories(filePath.getParent());
                        Files.copy(zis, filePath, StandardCopyOption.REPLACE_EXISTING);

                        String fileName = zipEntry.getName().toLowerCase();
						/*
						 * if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) {
						 * result.setExcelFile(filePath.toFile()); } else
						 */
                        if (isImageFile(fileName)) {
                            result.getImageFiles().put(
                                getFileNameWithoutPath(zipEntry.getName()),
                                filePath.toFile()
                            );
                        }
                    }
                    zis.closeEntry();
                }
            }

			/*
			 * if (result.getExcelFile() == null) { throw new
			 * RuntimeException("No Excel file found inside ZIP file"); }
			 */

            return result;

        } catch (IOException e) {
            log.error("ZIP file extraction failed", e);
            throw new RuntimeException("ZIP file extraction failed: " + e.getMessage());
        }
    }

    private boolean isImageFile(String fileName) {
        return fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") ||
               fileName.endsWith(".png") || fileName.endsWith(".gif") ||
               fileName.endsWith(".bmp") || fileName.endsWith(".webp");
    }

    private String getFileNameWithoutPath(String filePath) {
        return Paths.get(filePath).getFileName().toString();
    }

    private Path createTempDirectory() throws IOException {
        Path tempDir = Paths.get(zipFileUploadPath, "import_" + System.currentTimeMillis());
        Files.createDirectories(tempDir);
        return tempDir;
    }

    public void cleanupTempFiles(String extractionPath) {
        try {
            if (extractionPath != null) {
                Path path = Paths.get(extractionPath);
                if (Files.exists(path)) {
                    Files.walk(path)
                         .sorted(Comparator.reverseOrder())
                         .map(Path::toFile)
                         .forEach(File::delete);
                }
            }
        } catch (IOException e) {
            log.warn("Failed to clean up temporary files: {}", e.getMessage());
        }
    }
}

