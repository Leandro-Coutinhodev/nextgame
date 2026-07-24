package com.nextgame.app.services;

import com.nextgame.app.exceptions.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Armazenamento local de imagens (equivalente ao storage.py com backend "local").
 * Para produção, trocar por implementação S3 mantendo a mesma interface.
 */
@Service
@Slf4j
public class FileStorageService {

    @Value("${app.storage.local-path:./uploads}")
    private String basePath;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final long MAX_SIZE = 8L * 1024 * 1024; // 8MB

    public String upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Arquivo vazio");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("Arquivo excede o limite de 8MB");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BadRequestException("Tipo de arquivo não suportado (use jpg, png, webp ou gif)");
        }

        try {
            Path dir = Paths.get(basePath);
            Files.createDirectories(dir);

            String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + (ext != null ? "." + ext : "");
            Path target = dir.resolve(filename);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            log.info("Arquivo salvo: {}", filename);
            return filename;

        } catch (IOException e) {
            throw new RuntimeException("Falha ao salvar arquivo", e);
        }
    }

    public Resource serve(String filename) {
        Path path = Paths.get(basePath).resolve(filename).normalize();
        if (!path.startsWith(Paths.get(basePath).normalize())) {
            throw new BadRequestException("Caminho inválido");
        }
        return new FileSystemResource(path);
    }
}
