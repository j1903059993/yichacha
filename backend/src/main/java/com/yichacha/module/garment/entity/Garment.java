package com.yichacha.module.garment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("garments")
public class Garment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Long categoryId;
    private String styleNo;
    private String name;
    private String pinyin;
    private String barcode;
    private String season;
    private String fabric;
    private String colors;
    private String sizes;
    private String coverImage;
    private String imagesJson;
    private String tagsJson;
    /** UNIFIED(一期统一定价) | SKU_OVERRIDE(二期按SKU独立定价) */
    private String pricingMode;
    private BigDecimal costPrice;
    private BigDecimal wholesalePrice;
    private BigDecimal retailPrice;
    private BigDecimal floorPrice;
    private String remark;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
