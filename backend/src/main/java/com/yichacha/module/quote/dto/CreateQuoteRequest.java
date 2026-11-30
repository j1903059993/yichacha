package com.yichacha.module.quote.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateQuoteRequest {
    private String customerName;
    /** RETAIL | WHOLESALE */
    private String priceTier = "RETAIL";
    @NotEmpty(message = "报价商品明细不能为空")
    private List<QuoteItemDTO> items;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private String remark;
}
