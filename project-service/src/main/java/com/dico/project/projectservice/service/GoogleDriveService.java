package com.dico.project.projectservice.service;

import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.dico.project.projectservice.config.GoogleDriveConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoogleDriveService {

    @Qualifier("driveService")
    private final Drive googleDriveService;

    public String uploadImage(MultipartFile file, Long projectId, String projectName, String phase) throws IOException {
        String parentFolderId = GoogleDriveConfig.getFolderId();

        try {
            googleDriveService.files().get(parentFolderId)
                    .setFields("id")
                    .execute();
        } catch (com.google.api.client.googleapis.json.GoogleJsonResponseException e) {
            if (e.getStatusCode() == 404) {
                throw new IOException("La carpeta principal de Google Drive no fue encontrada o ha sido eliminada. Por favor, verifica el FOLDER_ID en GoogleDriveConfig.java", e);
            }
            throw e;
        }

        // 1. Crear o encontrar la carpeta del proyecto (e.g., 07-08-2025_ID_NombreProyecto)
        String projectFolderName = createFolderName(projectId, projectName);
        String projectFolderId = createOrGetFolder(projectFolderName, parentFolderId);

        // 2. Dentro de la carpeta del proyecto, crear o encontrar la subcarpeta de la fase (e.g., Interno)
        String phaseFolderId = createOrGetFolder(phase, projectFolderId);

        // 3. Preparar los metadatos del archivo para subirlo a la subcarpeta de la fase
        com.google.api.services.drive.model.File fileMetadata = new com.google.api.services.drive.model.File();
        fileMetadata.setName(file.getOriginalFilename());
        fileMetadata.setParents(Collections.singletonList(phaseFolderId));

        Path tempFile = Files.createTempFile("temp-", file.getOriginalFilename());
        file.transferTo(tempFile);
        FileContent mediaContent = new FileContent(file.getContentType(), tempFile.toFile());

        com.google.api.services.drive.model.File uploadedFile = googleDriveService.files().create(fileMetadata, mediaContent)
                .setFields("id, webViewLink, name")
                .execute();

        Files.delete(tempFile);

        return uploadedFile.getWebViewLink();
    }

    private String createFolderName(Long projectId, String projectName) {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return String.format("%s_%d_%s", currentDate.format(formatter), projectId, projectName);
    }

    private String createOrGetFolder(String folderName, String parentFolderId) throws IOException {
        String folderId = findFolder(folderName, parentFolderId);

        if (folderId == null) {
            File fileMetadata = new File();
            fileMetadata.setName(folderName);
            fileMetadata.setMimeType("application/vnd.google-apps.folder");
            fileMetadata.setParents(Collections.singletonList(parentFolderId));

            File folder = googleDriveService.files().create(fileMetadata)
                    .setFields("id")
                    .execute();
            folderId = folder.getId();
        }

        return folderId;
    }

    private String findFolder(String folderName, String parentFolderId) throws IOException {
        // Correct query to search for a folder that is NOT trashed
        String query = String.format("mimeType='application/vnd.google-apps.folder' and name='%s' and '%s' in parents and trashed=false", folderName, parentFolderId);

        FileList result = googleDriveService.files().list()
                .setQ(query)
                .setFields("files(id)")
                .setSpaces("drive")
                .execute();

        if (result.getFiles() != null && !result.getFiles().isEmpty()) {
            return result.getFiles().get(0).getId();
        }

        return null;
    }
}