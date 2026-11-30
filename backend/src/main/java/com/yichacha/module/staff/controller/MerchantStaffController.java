package com.yichacha.module.staff.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yichacha.common.api.Result;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.RequireRole;
import com.yichacha.common.security.UserContext;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import com.yichacha.module.staff.dto.CreateStaffRequest;
import com.yichacha.module.staff.entity.SysUser;
import com.yichacha.module.staff.mapper.SysUserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant/staff")
@RequireRole(RoleConstant.MERCHANT_OWNER)
@RequiredArgsConstructor
public class MerchantStaffController {

    private final SysUserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @GetMapping
    public Result<List<SysUser>> listStaff() {
        Long merchantId = UserContext.requireMerchantId();
        List<SysUser> list = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMerchantId, merchantId)
                .orderByAsc(SysUser::getCreatedAt));
        return Result.ok(list);
    }

    @PostMapping
    public Result<SysUser> createStaff(@Valid @RequestBody CreateStaffRequest req) {
        Long merchantId = UserContext.requireMerchantId();
        Merchant merchant = merchantMapper.selectById(merchantId);
        long currentCount = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMerchantId, merchantId));
        if (merchant != null && merchant.getMaxStaff() != null && currentCount >= merchant.getMaxStaff()) {
            throw new BusinessException("已达套餐员工数上限（" + merchant.getMaxStaff() + "人），请联系平台扩容");
        }

        SysUser user = new SysUser();
        user.setMerchantId(merchantId);
        user.setUsername(req.getUsername().trim());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname().trim());
        user.setPhone(req.getPhone());
        user.setRole(RoleConstant.MERCHANT_STAFF);
        user.setStatus("ACTIVE");
        userMapper.insert(user);
        return Result.ok(user);
    }

    @PatchMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long merchantId = UserContext.requireMerchantId();
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getId, id)
                .eq(SysUser::getMerchantId, merchantId));
        if (user == null) {
            throw new BusinessException(404, "员工不存在");
        }
        if (RoleConstant.MERCHANT_OWNER.equals(user.getRole())) {
            throw new BusinessException("不能禁用老板主账号");
        }
        String status = body.get("status");
        if (!"ACTIVE".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException("状态仅支持 ACTIVE 或 DISABLED");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.ok();
    }

    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long merchantId = UserContext.requireMerchantId();
        String newPwd = body.get("password");
        if (!StringUtils.hasText(newPwd) || newPwd.length() < 6) {
            throw new BusinessException("密码长度不能少于6位");
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getId, id)
                .eq(SysUser::getMerchantId, merchantId));
        if (user == null) {
            throw new BusinessException(404, "员工不存在");
        }
        user.setPasswordHash(passwordEncoder.encode(newPwd));
        userMapper.updateById(user);
        return Result.ok();
    }
}
