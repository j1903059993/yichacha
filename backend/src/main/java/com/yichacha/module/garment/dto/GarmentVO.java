package com.yichacha.module.garment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GarmentVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String styleNo;
    private String name;
    private String pinyin;
    private String barcode;
    private String season;
    private String fabric;
    private String colors;
    private String sizes;
    private String coverImage;
    private List<String> images;
    private List<String> tags;
    private String pricingMode;
    /** 仅商户老板可见，店员视角接口自动置空 */
    private BigDecimal costPrice;
    private BigDecimal wholesalePrice;
    private BigDecimal retailPrice;
    private BigDecimal floorPrice;
    private String remark;
    private String status;
    private List<GarmentSkuDTO> skus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
