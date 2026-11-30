package com.yichacha.module.quote.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("quote_records")
public class QuoteRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Long operatorId;
    private String operatorName;
    private String quoteNo;
    private String customerName;
    private String priceTier;
    private String itemsJson;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String remark;
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
