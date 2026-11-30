package com.yichacha.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.yichacha.common.security.LoginUser;
import com.yichacha.common.security.UserContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

/**
 * MyBatis-Plus 核心配置：
 * 1. 多租户自动行级隔离（TenantLineInnerInterceptor）：自动为商户域业务表拼接 merchant_id = ?
 * 2. MySQL 分页插件（PaginationInnerInterceptor）
 */
@Configuration
public class MybatisPlusConfig {

    private static final Set<String> TENANT_TABLES = Set.of(
            "categories",
            "garments",
            "garment_skus",
            "price_bundles",
            "price_bundle_items",
            "quote_records"
    );

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 1. 多租户插件（必须放在分页插件之前）
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                LoginUser user = UserContext.get();
                if (user == null || user.getMerchantId() == null) {
                    return new LongValue(-1L);
                }
                return new LongValue(user.getMerchantId());
            }

            @Override
            public String getTenantIdColumn() {
                return "merchant_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                if (UserContext.isIgnoreTenant() || UserContext.isPlatformAdmin()) {
                    return true;
                }
                String normalized = tableName.replace("`", "").toLowerCase();
                return !TENANT_TABLES.contains(normalized);
            }
        }));

        // 2. 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
