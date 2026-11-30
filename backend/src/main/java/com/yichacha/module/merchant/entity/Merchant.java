package com.yichacha.module.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("merchants")
public class Merchant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String code;
    private String contactName;
    private String contactPhone;
    private String address;
    private String logoUrl;
    private String quoteFooter;
    private String status;
    private LocalDateTime expireAt;
    private Integer maxGarments;
    private Integer maxStaff;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
