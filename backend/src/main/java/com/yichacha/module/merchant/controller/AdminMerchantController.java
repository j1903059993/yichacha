package com.yichacha.module.merchant.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yichacha.common.api.PageResult;
import com.yichacha.common.api.Result;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.AuthInterceptor;
import com.yichacha.common.security.RequireRole;
import com.yichacha.module.category.entity.Category;
import com.yichacha.module.category.mapper.CategoryMapper;
import com.yichacha.module.garment.mapper.GarmentMapper;
import com.yichacha.module.merchant.dto.CreateMerchantRequest;
import com.yichacha.module.merchant.dto.UpdateMerchantRequest;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import com.yichacha.module.quote.mapper.QuoteRecordMapper;
import com.yichacha.module.staff.entity.SysUser;
import com.yichacha.module.staff.mapper.SysUserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 平台总管理后台：商户管理与平台数据看板
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole(RoleConstant.PLATFORM_ADMIN)
@RequiredArgsConstructor
public class AdminMerchantController {

    private final MerchantMapper merchantMapper;
    private final SysUserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final GarmentMapper garmentMapper;
    private final QuoteRecordMapper quoteRecordMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        long totalMerchants = merchantMapper.selectCount(null);
        long activeMerchants = merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, "ACTIVE")
                .gt(Merchant::getExpireAt, LocalDateTime.now()));
        long expiringSoon = merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, "ACTIVE")
                .between(Merchant::getExpireAt, LocalDateTime.now(), LocalDateTime.now().plusDays(15)));
        long totalGarments = garmentMapper.selectCount(null);
        long totalQuotes = quoteRecordMapper.selectCount(null);

        return Result.ok(Map.of(
                "totalMerchants", totalMerchants,
                "activeMerchants", activeMerchants,
                "expiringSoon", expiringSoon,
                "totalGarments", totalGarments,
                "totalQuotes", totalQuotes
        ));
    }

    @GetMapping("/merchants")
    public Result<PageResult<Merchant>> listMerchants(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Merchant::getName, keyword)
                    .or().like(Merchant::getCode, keyword)
                    .or().like(Merchant::getContactPhone, keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Merchant::getStatus, status);
        }
        wrapper.orderByDesc(Merchant::getCreatedAt);
        Page<Merchant> result = merchantMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @PostMapping("/merchants")
    @Transactional(rollbackFor = Exception.class)
    public Result<Merchant> createMerchant(@Valid @RequestBody CreateMerchantRequest req) {
        Long existsUser = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getOwnerUsername().trim()));
        if (existsUser > 0) {
            throw new BusinessException("老板登录账号已存在，请更换");
        }

        Merchant merchant = new Merchant();
        merchant.setName(req.getName().trim());
        merchant.setCode(req.getCode().trim());
        merchant.setContactName(req.getContactName());
        merchant.setContactPhone(req.getContactPhone());
        merchant.setAddress(req.getAddress());
        merchant.setQuoteFooter("感谢惠顾，价格以当日沟通为准");
        merchant.setStatus("ACTIVE");
        merchant.setExpireAt(req.getExpireAt());
        merchant.setMaxGarments(req.getMaxGarments() != null ? req.getMaxGarments() : 2000);
        merchant.setMaxStaff(req.getMaxStaff() != null ? req.getMaxStaff() : 10);
        merchant.setRemark(req.getRemark());
        merchantMapper.insert(merchant);

        // 初始化商户老板账号
        SysUser owner = new SysUser();
        owner.setMerchantId(merchant.getId());
        owner.setUsername(req.getOwnerUsername().trim());
        owner.setPasswordHash(passwordEncoder.encode(req.getOwnerPassword()));
        owner.setNickname(StringUtils.hasText(req.getOwnerNickname()) ? req.getOwnerNickname() : merchant.getName() + "店主");
        owner.setPhone(req.getContactPhone());
        owner.setRole(RoleConstant.MERCHANT_OWNER);
        owner.setStatus("ACTIVE");
        userMapper.insert(owner);

        // 自动初始化常见服饰默认分类，开箱即用
        List<String> defaults = List.of("上衣", "连衣裙", "裤装", "外套", "套装");
        for (int i = 0; i < defaults.size(); i++) {
            Category cat = new Category();
            cat.setMerchantId(merchant.getId());
            cat.setName(defaults.get(i));
            cat.setSortOrder((i + 1) * 10);
            categoryMapper.insert(cat);
        }

        return Result.ok(merchant);
    }

    @PutMapping("/merchants/{id}")
    public Result<Merchant> updateMerchant(@PathVariable Long id, @RequestBody UpdateMerchantRequest req) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商户不存在");
        }
        if (StringUtils.hasText(req.getName())) merchant.setName(req.getName().trim());
        if (req.getContactName() != null) merchant.setContactName(req.getContactName());
        if (req.getContactPhone() != null) merchant.setContactPhone(req.getContactPhone());
        if (req.getAddress() != null) merchant.setAddress(req.getAddress());
        if (StringUtils.hasText(req.getStatus())) merchant.setStatus(req.getStatus());
        if (req.getExpireAt() != null) merchant.setExpireAt(req.getExpireAt());
        if (req.getMaxGarments() != null) merchant.setMaxGarments(req.getMaxGarments());
        if (req.getMaxStaff() != null) merchant.setMaxStaff(req.getMaxStaff());
        if (req.getRemark() != null) merchant.setRemark(req.getRemark());
        merchantMapper.updateById(merchant);

        evictMerchantCache(id);
        return Result.ok(merchant);
    }

    @PostMapping("/merchants/{id}/reset-owner-password")
    public Result<Void> resetOwnerPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newPassword = body.get("password");
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能少于6位");
        }
        SysUser owner = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMerchantId, id)
                .eq(SysUser::getRole, RoleConstant.MERCHANT_OWNER)
                .last("LIMIT 1"));
        if (owner == null) {
            throw new BusinessException(404, "未找到该商户老板账号");
        }
        owner.setPasswordHash(passwordEncoder.encode(newPassword));
        userMapper.updateById(owner);
        return Result.ok();
    }

    private void evictMerchantCache(Long merchantId) {
        try {
            redisTemplate.delete(AuthInterceptor.MERCHANT_STATE_CACHE_PREFIX + merchantId);
        } catch (Exception ignored) {
        }
    }
}
