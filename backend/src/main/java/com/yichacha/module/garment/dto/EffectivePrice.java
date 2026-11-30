package com.yichacha.module.garment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EffectivePrice {
    private BigDecimal costPrice;
    private BigDecimal wholesalePrice;
    private BigDecimal retailPrice;
    private BigDecimal floorPrice;
    /** UNIFIED | SKU_OVERRIDE */
    private String source;
}
