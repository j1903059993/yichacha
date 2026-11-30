package com.yichacha.module.garment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GarmentRequest {
    private Long categoryId;

    @NotBlank(message = "款号不能为空")
    private String styleNo;

    @NotBlank(message = "服饰名称不能为空")
    private String name;

    private String barcode;
    private String season;
    private String fabric;
    private String colors;
    private String sizes;
    private String coverImage;
    private List<String> images;
    private List<String> tags;

    /** UNIFIED(默认统一定价) | SKU_OVERRIDE(按SKU独立价) */
    private String pricingMode = "UNIFIED";

    private BigDecimal costPrice;
    private BigDecimal wholesalePrice;

    @NotNull(message = "对外零售报价不能为空")
    private BigDecimal retailPrice;

    private BigDecimal floorPrice;
    private String remark;
    private String status = "ON_SALE";

    /** 二期可选：按颜色/尺码配置 SKU 及独立覆写价 */
    private List<GarmentSkuDTO> skus;
}
