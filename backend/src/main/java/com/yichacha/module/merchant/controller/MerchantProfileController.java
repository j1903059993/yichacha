package com.yichacha.module.merchant.controller;

import com.yichacha.common.api.Result;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.RequireRole;
import com.yichacha.common.security.UserContext;
import com.yichacha.module.merchant.dto.UpdateProfileRequest;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/merchant/profile")
@RequireRole({RoleConstant.MERCHANT_OWNER, RoleConstant.MERCHANT_STAFF})
@RequiredArgsConstructor
public class MerchantProfileController {

    private final MerchantMapper merchantMapper;

    @GetMapping
    public Result<Merchant> getProfile() {
        Merchant merchant = merchantMapper.selectById(UserContext.requireMerchantId());
        if (merchant == null) {
            throw new BusinessException(404, "商户信息不存在");
        }
        return Result.ok(merchant);
    }

    @PutMapping
    @RequireRole(RoleConstant.MERCHANT_OWNER)
    public Result<Merchant> updateProfile(@RequestBody UpdateProfileRequest req) {
        Merchant merchant = merchantMapper.selectById(UserContext.requireMerchantId());
        if (merchant == null) {
            throw new BusinessException(404, "商户信息不存在");
        }
        if (StringUtils.hasText(req.getName())) merchant.setName(req.getName().trim());
        if (req.getContactName() != null) merchant.setContactName(req.getContactName());
        if (req.getContactPhone() != null) merchant.setContactPhone(req.getContactPhone());
        if (req.getAddress() != null) merchant.setAddress(req.getAddress());
        if (req.getLogoUrl() != null) merchant.setLogoUrl(req.getLogoUrl());
        if (req.getQuoteFooter() != null) merchant.setQuoteFooter(req.getQuoteFooter());
        merchantMapper.updateById(merchant);
        return Result.ok(merchant);
    }
}
