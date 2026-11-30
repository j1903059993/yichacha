package com.yichacha.module.garment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("garment_skus")
public class GarmentSku {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Long garmentId;
    private String skuCode;
    private String color;
    private String size;
    private String specsJson;
    private BigDecimal costPrice;
    private BigDecimal wholesalePrice;
    private BigDecimal retailPrice;
    private BigDecimal floorPrice;
    private Integer stock;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
