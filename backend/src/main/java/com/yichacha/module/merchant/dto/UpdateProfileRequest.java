package com.yichacha.module.merchant.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String name;
    private String contactName;
    private String contactPhone;
    private String address;
    private String logoUrl;
    private String quoteFooter;
}
