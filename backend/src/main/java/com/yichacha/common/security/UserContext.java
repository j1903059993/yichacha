package com.yichacha.common.security;

import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.exception.BusinessException;

public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> IGNORE_TENANT = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return user;
    }

    public static Long requireMerchantId() {
        LoginUser user = require();
        if (user.getMerchantId() == null) {
            throw new BusinessException(403, "当前账号未绑定商户");
        }
        return user.getMerchantId();
    }

    public static boolean isPlatformAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && RoleConstant.PLATFORM_ADMIN.equals(user.getRole());
    }

    public static boolean isMerchantOwner() {
        LoginUser user = HOLDER.get();
        return user != null && RoleConstant.MERCHANT_OWNER.equals(user.getRole());
    }

    public static boolean isMerchantStaff() {
        LoginUser user = HOLDER.get();
        return user != null && RoleConstant.MERCHANT_STAFF.equals(user.getRole());
    }

    public static void setIgnoreTenant(boolean ignore) {
        IGNORE_TENANT.set(ignore);
    }

    public static boolean isIgnoreTenant() {
        return Boolean.TRUE.equals(IGNORE_TENANT.get());
    }

    public static void clear() {
        HOLDER.remove();
        IGNORE_TENANT.remove();
    }
}
