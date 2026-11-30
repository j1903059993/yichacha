package com.yichacha.common.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储抽象接口：一期默认本地磁盘实现，二期可无缝切换阿里云 OSS / 腾讯云 COS
 */
public interface StorageService {
    String upload(Long merchantId, MultipartFile file);
}
