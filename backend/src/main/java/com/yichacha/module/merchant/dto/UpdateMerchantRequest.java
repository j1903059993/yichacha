package com.yichacha.module.merchant.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateMerchantRequest {
    private String name;
    private String contactName;
    private String contactPhone;
    private String address;
    private String status;
    private LocalDateTime expireAt;
    private Integer maxGarments;
    private Integer maxStaff;
    private String remark;
}
