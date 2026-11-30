package com.yichacha.module.quote.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class QuoteItemDTO {
    private Long garmentId;
    private Long skuId;
    private String styleNo;
    private String name;
    private String specText;
    private String coverImage;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
