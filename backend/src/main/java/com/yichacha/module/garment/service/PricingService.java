package com.yichacha.module.garment.service;

import com.yichacha.module.garment.dto.EffectivePrice;
import com.yichacha.module.garment.entity.Garment;
import com.yichacha.module.garment.entity.GarmentSku;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 统一计价引擎：
 * - 一期默认走 Garment 主表统一定价（pricingMode = UNIFIED）
 * - 二期启用 SKU 独立定价时，若 SKU 字段非空则优先使用 SKU 独立价，为空自动回退主表统一定价
 * - 后续搭配组合价（price_bundles）也可在此服务统一计算，无需改动前端核心报价契约
 */
@Service
public class PricingService {

    public EffectivePrice resolvePrice(Garment garment, GarmentSku sku, boolean maskCostPrice) {
        if (garment == null) {
            return EffectivePrice.builder().source("UNIFIED").build();
        }
        boolean useSkuOverride = sku != null && "SKU_OVERRIDE".equalsIgnoreCase(garment.getPricingMode());

        BigDecimal retail = coalesce(useSkuOverride ? sku.getRetailPrice() : null, garment.getRetailPrice());
        BigDecimal wholesale = coalesce(useSkuOverride ? sku.getWholesalePrice() : null, garment.getWholesalePrice());
        BigDecimal floor = coalesce(useSkuOverride ? sku.getFloorPrice() : null, garment.getFloorPrice());
        BigDecimal cost = maskCostPrice
                ? null
                : coalesce(useSkuOverride ? sku.getCostPrice() : null, garment.getCostPrice());

        boolean overridden = useSkuOverride && (
                sku.getRetailPrice() != null
                        || sku.getWholesalePrice() != null
                        || sku.getFloorPrice() != null
                        || (!maskCostPrice && sku.getCostPrice() != null)
        );

        return EffectivePrice.builder()
                .retailPrice(retail)
                .wholesalePrice(wholesale)
                .floorPrice(floor)
                .costPrice(cost)
                .source(overridden ? "SKU_OVERRIDE" : "UNIFIED")
                .build();
    }

    private BigDecimal coalesce(BigDecimal preferred, BigDecimal fallback) {
        return preferred != null ? preferred : fallback;
    }
}
