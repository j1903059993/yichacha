package com.yichacha.common.storage;

import com.yichacha.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    private static final Set<String> ALLOWED_EXTS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final Path rootDir;
    private final String publicPrefix;

    public LocalStorageService(
            @Value("${yichacha.storage.local-dir:./uploads}") String localDir,
            @Value("${yichacha.storage.public-prefix:/uploads}") String publicPrefix) {
        this.rootDir = Paths.get(localDir).toAbsolutePath().normalize();
        this.publicPrefix = publicPrefix.endsWith("/") ? publicPrefix.substring(0, publicPrefix.length() - 1) : publicPrefix;
    }

    @Override
    public String upload(Long merchantId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        String original = file.getOriginalFilename();
        String ext = "jpg";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!ALLOWED_EXTS.contains(ext)) {
            throw new BusinessException("仅支持上传 jpg/jpeg/png/webp/gif 格式图片");
        }
        String tenantFolder = merchantId != null ? "m" + merchantId : "platform";
        String dateFolder = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        Path targetDir = rootDir.resolve(tenantFolder).resolve(dateFolder);
        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(filename);
            file.transferTo(targetFile);
        } catch (IOException e) {
            throw new BusinessException(500, "图片保存失败：" + e.getMessage());
        }
        return publicPrefix + "/" + tenantFolder + "/" + dateFolder + "/" + filename;
    }
}
