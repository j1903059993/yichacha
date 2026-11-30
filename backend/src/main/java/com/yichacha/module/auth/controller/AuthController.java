package com.yichacha.module.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yichacha.common.api.Result;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.JwtUtil;
import com.yichacha.common.security.LoginUser;
import com.yichacha.common.security.UserContext;
import com.yichacha.module.auth.dto.LoginRequest;
import com.yichacha.module.auth.dto.LoginResponse;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import com.yichacha.module.staff.entity.SysUser;
import com.yichacha.module.staff.mapper.SysUserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        return Result.ok(Map.of("status", "UP", "service", "yichacha-backend"));
    }

    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(400, "账号或密码错误");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        String merchantName = null;
        if (user.getMerchantId() != null) {
            Merchant merchant = merchantMapper.selectById(user.getMerchantId());
            if (merchant == null || !"ACTIVE".equals(merchant.getStatus())) {
                throw new BusinessException(403, "所属商户已被停用，请联系平台管理员");
            }
            if (merchant.getExpireAt() != null && merchant.getExpireAt().isBefore(LocalDateTime.now())) {
                throw new BusinessException(403, "所属商户服务已到期，请联系平台管理员续期");
            }
            merchantName = merchant.getName();
        }

        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        LoginUser loginUser = LoginUser.builder()
                .userId(user.getId())
                .merchantId(user.getMerchantId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .build();

        String token = jwtUtil.generateToken(loginUser);
        return Result.ok(LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .merchantId(user.getMerchantId())
                .merchantName(merchantName)
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .build());
    }

    @GetMapping("/auth/me")
    public Result<LoginResponse> me() {
        LoginUser current = UserContext.require();
        String merchantName = null;
        if (current.getMerchantId() != null) {
            Merchant merchant = merchantMapper.selectById(current.getMerchantId());
            if (merchant != null) {
                merchantName = merchant.getName();
            }
        }
        return Result.ok(LoginResponse.builder()
                .userId(current.getUserId())
                .merchantId(current.getMerchantId())
                .merchantName(merchantName)
                .username(current.getUsername())
                .nickname(current.getNickname())
                .role(current.getRole())
                .build());
    }
}
