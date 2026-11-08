package com.tianshi.hub.service;

import com.tianshi.hub.config.AppProperties;
import com.tianshi.hub.exception.FileStorageException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileStorageService {

    public static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    public static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "webm");
    public static final Set<String> AUDIO_EXTENSIONS = Set.of("mp3", "m4a", "wav", "ogg");
    private static final int MAGIC_BYTES_READ_LIMIT = 12;
    private static final Map<String, MagicBytesMatcher> IMAGE_MAGIC_BYTES = createImageMagicBytes();

    private final Path uploadRoot;
    private final long maxSizeBytes;
    private final long videoMaxSizeBytes;
    private final long audioMaxSizeBytes;

    public FileStorageService(AppProperties properties) {
        this.uploadRoot = Path.of(properties.getUploadDir()).toAbsolutePath().normalize();
        this.maxSizeBytes = properties.getUpload().getMaxSize().toBytes();
        this.videoMaxSizeBytes = properties.getUpload().getVideoMaxSize().toBytes();
        this.audioMaxSizeBytes = properties.getUpload().getAudioMaxSize().toBytes();
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException exception) {
            throw new FileStorageException("无法创建上传目录", exception);
        }
    }

    public String store(MultipartFile file) {
        return store(file, IMAGE_EXTENSIONS);
    }

    /** 视频：只校验扩展名与体积（浏览器按扩展名/MIME 播放，不做 magic bytes）。 */
    public String storeVideo(MultipartFile file) {
        return store(file, VIDEO_EXTENSIONS, videoMaxSizeBytes, false);
    }

    /** 音频：同样只校验扩展名与体积。 */
    public String storeAudio(MultipartFile file) {
        return store(file, AUDIO_EXTENSIONS, audioMaxSizeBytes, false);
    }

    public String store(MultipartFile file, Set<String> allowedExtensions) {
        return store(file, allowedExtensions, maxSizeBytes, true);
    }

    private String store(MultipartFile file, Set<String> allowedExtensions, long maxBytes, boolean checkMagic) {
        validate(file, allowedExtensions, maxBytes, checkMagic);
        String extension = extractExtension(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "." + extension;
        Path target = uploadRoot.resolve(fileName).normalize();
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new FileStorageException("保存文件失败", exception);
        }
        return "/uploads/" + fileName;
    }

    public Path resolve(String relativePath) {
        String normalized = normalizeRelativePath(relativePath);
        Path resolved = uploadRoot.resolve(normalized).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new FileStorageException("非法文件路径");
        }
        return resolved;
    }

    public void delete(String relativePath) {
        Path path = resolve(relativePath);
        try {
            Files.deleteIfExists(path);
        } catch (IOException exception) {
            throw new FileStorageException("删除文件失败", exception);
        }
    }

    public List<StoredFile> listImageFiles() {
        if (!Files.exists(uploadRoot)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(uploadRoot)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(this::isImageFile)
                    .sorted(Comparator.comparingLong(this::lastModifiedEpoch).reversed())
                    .map(this::toStoredFile)
                    .toList();
        } catch (IOException exception) {
            throw new FileStorageException("读取上传目录失败", exception);
        }
    }

    private void validate(MultipartFile file, Set<String> allowedExtensions, long maxBytes, boolean checkMagic) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("文件不能为空");
        }
        if (file.getSize() > maxBytes) {
            throw new FileStorageException("文件不能超过 " + maxBytes / 1024 / 1024 + "MB");
        }
        String extension = extractExtension(file.getOriginalFilename());
        if (!allowedExtensions.contains(extension)) {
            throw new FileStorageException("不支持的文件类型");
        }
        if (checkMagic) {
            validateImageMagicBytes(file, extension);
        }
    }

    private void validateImageMagicBytes(MultipartFile file, String extension) {
        MagicBytesMatcher matcher = IMAGE_MAGIC_BYTES.get(extension);
        if (matcher == null) {
            return;
        }
        byte[] header = new byte[MAGIC_BYTES_READ_LIMIT];
        int bytesRead;
        try (InputStream inputStream = file.getInputStream()) {
            bytesRead = inputStream.read(header);
        } catch (IOException exception) {
            throw new FileStorageException("读取文件内容失败", exception);
        }
        if (bytesRead < 0 || !matcher.matches(header, bytesRead)) {
            throw new FileStorageException("文件内容与扩展名不匹配");
        }
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new FileStorageException("文件名不能为空");
        }
        String sanitized = Path.of(originalFilename).getFileName().toString();
        int dotIndex = sanitized.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == sanitized.length() - 1) {
            throw new FileStorageException("文件必须包含扩展名");
        }
        return sanitized.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String normalizeRelativePath(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw new FileStorageException("文件路径不能为空");
        }
        String normalized = relativePath.trim().replace('\\', '/');
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.startsWith("uploads/")) {
            normalized = normalized.substring("uploads/".length());
        }
        return normalized;
    }

    private boolean isImageFile(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == name.length() - 1) {
            return false;
        }
        return IMAGE_EXTENSIONS.contains(name.substring(dotIndex + 1));
    }

    private long lastModifiedEpoch(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException exception) {
            return 0L;
        }
    }

    private StoredFile toStoredFile(Path path) {
        try {
            long size = Files.size(path);
            LocalDateTime lastModifiedAt = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(Files.getLastModifiedTime(path).toMillis()),
                    ZoneId.systemDefault()
            );
            String name = path.getFileName().toString();
            return new StoredFile(name, size, lastModifiedAt, "/uploads/" + name);
        } catch (IOException exception) {
            throw new FileStorageException("读取文件信息失败", exception);
        }
    }

    public record StoredFile(String name, long size, LocalDateTime lastModifiedAt, String url) {
    }

    private static Map<String, MagicBytesMatcher> createImageMagicBytes() {
        Map<String, MagicBytesMatcher> matchers = new HashMap<>();
        MagicBytesMatcher jpeg = (header, bytesRead) -> bytesRead >= 3
                && unsigned(header[0]) == 0xFF
                && unsigned(header[1]) == 0xD8
                && unsigned(header[2]) == 0xFF;
        matchers.put("jpg", jpeg);
        matchers.put("jpeg", jpeg);
        matchers.put("png", (header, bytesRead) -> bytesRead >= 4
                && unsigned(header[0]) == 0x89
                && unsigned(header[1]) == 0x50
                && unsigned(header[2]) == 0x4E
                && unsigned(header[3]) == 0x47);
        matchers.put("gif", (header, bytesRead) -> bytesRead >= 4
                && unsigned(header[0]) == 0x47
                && unsigned(header[1]) == 0x49
                && unsigned(header[2]) == 0x46
                && unsigned(header[3]) == 0x38);
        matchers.put("webp", (header, bytesRead) -> bytesRead >= 12
                && unsigned(header[0]) == 0x52
                && unsigned(header[1]) == 0x49
                && unsigned(header[2]) == 0x46
                && unsigned(header[3]) == 0x46
                && unsigned(header[8]) == 0x57
                && unsigned(header[9]) == 0x45
                && unsigned(header[10]) == 0x42
                && unsigned(header[11]) == 0x50);
        return Map.copyOf(matchers);
    }

    private static int unsigned(byte value) {
        return value & 0xFF;
    }

    @FunctionalInterface
    private interface MagicBytesMatcher {
        boolean matches(byte[] header, int bytesRead);
    }
}
