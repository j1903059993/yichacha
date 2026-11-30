package com.yichacha.module.merchant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateMerchantRequest {
    @NotBlank(message = "商户名称不能为空")
    private String name;

    @NotBlank(message = "商户编码不能为空")
    private String code;

    private String contactName;
    private String contactPhone;
    private String address;

    @NotNull(message = "到期时间不能为空")
    private LocalDateTime expireAt;

    @Min(value = 10, message = "最大服饰数不能小于10")
    private Integer maxGarments = 2000;

    @Min(value = 1, message = "最大员工数不能小于1")
    private Integer maxStaff = 10;

    private String remark;

    // 同步创建商户老板初始账号
    @NotBlank(message = "老板登录账号不能为空")
    private String ownerUsername;

    @NotBlank(message = "老板初始密码不能为空")
    private String ownerPassword;

    private String ownerNickname;
}
