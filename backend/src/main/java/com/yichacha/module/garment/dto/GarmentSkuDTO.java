package com.yichacha.module.garment.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GarmentSkuDTO {
    private Long id;
    private String skuCode;
    private String color;
    private String size;
    /** 独立价：为空表示继承服饰主表统一定价 */
    private BigDecimal costPrice;
    private BigDecimal wholesalePrice;
    private BigDecimal retailPrice;
    private BigDecimal floorPrice;
    private Integer stock;
}
