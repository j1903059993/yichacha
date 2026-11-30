package com.yichacha;

import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.security.JwtUtil;
import com.yichacha.common.security.LoginUser;
import com.yichacha.common.util.PinyinUtil;
import com.yichacha.module.garment.dto.EffectivePrice;
import com.yichacha.module.garment.entity.Garment;
import com.yichacha.module.garment.entity.GarmentSku;
import com.yichacha.module.garment.service.PricingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CoreDomainTests {

    @Test
    void testPinyinInitialsForFastSearch() {
        assertEquals("fsflshlyqyc8801", PinyinUtil.toInitials("法式方领碎花连衣裙YC8801"));
        assertEquals("bszzdxks", PinyinUtil.toInitials("冰丝针织短袖开衫"));
        assertEquals("", PinyinUtil.toInitials("   "));
    }

    @Test
    void testJwtRoundTrip() {
        JwtUtil jwtUtil = new JwtUtil("Test_Secret_Key_Must_Be_Long_Enough_For_HMAC_SHA256_Signing_123456!", 24);
        LoginUser original = LoginUser.builder()
                .userId(10L)
                .merchantId(5L)
                .username("demo_boss")
                .nickname("林老板")
                .role(RoleConstant.MERCHANT_OWNER)
                .build();
        String token = jwtUtil.generateToken(original);
        LoginUser parsed = jwtUtil.parseToken(token);

        assertEquals(10L, parsed.getUserId());
        assertEquals(5L, parsed.getMerchantId());
        assertEquals("demo_boss", parsed.getUsername());
        assertEquals(RoleConstant.MERCHANT_OWNER, parsed.getRole());
    }

    @Test
    void testPricingServiceUnifiedAndSkuOverrideAndStaffMasking() {
        PricingService pricingService = new PricingService();

        Garment garment = new Garment();
        garment.setPricingMode("UNIFIED");
        garment.setCostPrice(new BigDecimal("50.00"));
        garment.setWholesalePrice(new BigDecimal("88.00"));
        garment.setRetailPrice(new BigDecimal("159.00"));
        garment.setFloorPrice(new BigDecimal("120.00"));

        // 1. 统一定价（老板视角：含成本价）
        EffectivePrice ownerUnified = pricingService.resolvePrice(garment, null, false);
        assertEquals("UNIFIED", ownerUnified.getSource());
        assertEquals(new BigDecimal("50.00"), ownerUnified.getCostPrice());
        assertEquals(new BigDecimal("159.00"), ownerUnified.getRetailPrice());

        // 2. 统一定价（店员视角：成本价强制脱敏为 null）
        EffectivePrice staffUnified = pricingService.resolvePrice(garment, null, true);
        assertNull(staffUnified.getCostPrice());
        assertEquals(new BigDecimal("159.00"), staffUnified.getRetailPrice());

        // 3. 二期 SKU 独立定价：大码零售价 +20，批发价未设自动继承主表
        garment.setPricingMode("SKU_OVERRIDE");
        GarmentSku xlSku = new GarmentSku();
        xlSku.setSize("XXL");
        xlSku.setRetailPrice(new BigDecimal("179.00"));

        EffectivePrice skuPrice = pricingService.resolvePrice(garment, xlSku, false);
        assertEquals("SKU_OVERRIDE", skuPrice.getSource());
        assertEquals(new BigDecimal("179.00"), skuPrice.getRetailPrice());
        assertEquals(new BigDecimal("88.00"), skuPrice.getWholesalePrice());
    }
}
