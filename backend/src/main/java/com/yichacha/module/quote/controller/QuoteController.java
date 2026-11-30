package com.yichacha.module.quote.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yichacha.common.api.PageResult;
import com.yichacha.common.api.Result;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.LoginUser;
import com.yichacha.common.security.RequireRole;
import com.yichacha.common.security.UserContext;
import com.yichacha.module.quote.dto.CreateQuoteRequest;
import com.yichacha.module.quote.dto.QuoteItemDTO;
import com.yichacha.module.quote.entity.QuoteRecord;
import com.yichacha.module.quote.mapper.QuoteRecordMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/merchant/quotes")
@RequireRole({RoleConstant.MERCHANT_OWNER, RoleConstant.MERCHANT_STAFF})
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteRecordMapper quoteRecordMapper;
    private final ObjectMapper objectMapper;

    @GetMapping
    public Result<PageResult<QuoteRecord>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<QuoteRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(QuoteRecord::getCustomerName, keyword)
                    .or().like(QuoteRecord::getQuoteNo, keyword)
                    .or().like(QuoteRecord::getRemark, keyword));
        }
        wrapper.orderByDesc(QuoteRecord::getCreatedAt);
        Page<QuoteRecord> result = quoteRecordMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @PostMapping
    public Result<QuoteRecord> create(@Valid @RequestBody CreateQuoteRequest req) {
        LoginUser current = UserContext.require();

        BigDecimal original = BigDecimal.ZERO;
        for (QuoteItemDTO item : req.getItems()) {
            int qty = item.getQuantity() != null && item.getQuantity() > 0 ? item.getQuantity() : 1;
            BigDecimal price = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
            BigDecimal sub = price.multiply(BigDecimal.valueOf(qty));
            item.setQuantity(qty);
            item.setSubtotal(sub);
            original = original.add(sub);
        }

        BigDecimal discount = req.getDiscountAmount() != null ? req.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal total = original.subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        String quoteNo = "Q" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(100, 999);

        String itemsJson;
        try {
            itemsJson = objectMapper.writeValueAsString(req.getItems());
        } catch (Exception e) {
            throw new BusinessException(500, "报价单序列化失败");
        }

        QuoteRecord record = new QuoteRecord();
        record.setOperatorId(current.getUserId());
        record.setOperatorName(current.getNickname());
        record.setQuoteNo(quoteNo);
        record.setCustomerName(req.getCustomerName());
        record.setPriceTier(StringUtils.hasText(req.getPriceTier()) ? req.getPriceTier() : "RETAIL");
        record.setItemsJson(itemsJson);
        record.setOriginalAmount(original);
        record.setDiscountAmount(discount);
        record.setTotalAmount(total);
        record.setRemark(req.getRemark());
        quoteRecordMapper.insert(record);

        return Result.ok(record);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        quoteRecordMapper.deleteById(id);
        return Result.ok();
    }
}
