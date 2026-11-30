package com.yichacha.common.security;

import com.yichacha.common.exception.BusinessException;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 统一认证、多租户状态校验与角色鉴权拦截器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    public static final String MERCHANT_STATE_CACHE_PREFIX = "yichacha:merchant:state:";

    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(401, "请先登录");
        }

        LoginUser loginUser;
        try {
            loginUser = jwtUtil.parseToken(header.substring(7));
        } catch (Exception e) {
            throw new BusinessException(401, "登录态无效或已过期，请重新登录");
        }

        // 商户端账号实时校验所属商户是否被平台禁用或已到期
        if (loginUser.getMerchantId() != null) {
            validateMerchantAvailable(loginUser.getMerchantId());
        }

        UserContext.set(loginUser);

        // 角色权限校验
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null) {
            boolean matched = Arrays.asList(requireRole.value()).contains(loginUser.getRole());
            if (!matched) {
                throw new BusinessException(403, "无权访问该功能");
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void validateMerchantAvailable(Long merchantId) {
        String key = MERCHANT_STATE_CACHE_PREFIX + merchantId;
        String cached = null;
        try {
            cached = redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.debug("Redis unavailable during merchant status lookup, falling back to DB: {}", e.getMessage());
        }

        if ("OK".equals(cached)) {
            return;
        }
        if ("DISABLED".equals(cached)) {
            throw new BusinessException(403, "当前商户已被平台停用，请联系管理员");
        }
        if ("EXPIRED".equals(cached)) {
            throw new BusinessException(403, "当前商户服务已到期，请联系管理员续期");
        }

        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null || !"ACTIVE".equals(merchant.getStatus())) {
            cacheState(key, "DISABLED");
            throw new BusinessException(403, "当前商户已被平台停用，请联系管理员");
        }
        if (merchant.getExpireAt() != null && merchant.getExpireAt().isBefore(LocalDateTime.now())) {
            cacheState(key, "EXPIRED");
            throw new BusinessException(403, "当前商户服务已到期，请联系管理员续期");
        }
        cacheState(key, "OK");
    }

    private void cacheState(String key, String value) {
        try {
            redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(60));
        } catch (Exception ignored) {
        }
    }
}
