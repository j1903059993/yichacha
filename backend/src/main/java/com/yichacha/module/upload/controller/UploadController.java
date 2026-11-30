package com.yichacha.module.upload.controller;

import com.yichacha.common.api.Result;
import com.yichacha.common.security.LoginUser;
import com.yichacha.common.security.UserContext;
import com.yichacha.common.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final StorageService storageService;

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        LoginUser user = UserContext.require();
        String url = storageService.upload(user.getMerchantId(), file);
        return Result.ok(Map.of("url", url));
    }
}
