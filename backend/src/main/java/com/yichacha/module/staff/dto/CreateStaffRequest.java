package com.yichacha.module.staff.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateStaffRequest {
    @NotBlank(message = "登录账号不能为空")
    private String username;

    @NotBlank(message = "初始密码不能为空")
    private String password;

    @NotBlank(message = "员工姓名不能为空")
    private String nickname;

    private String phone;
}
