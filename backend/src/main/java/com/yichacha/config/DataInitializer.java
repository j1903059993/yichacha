package com.yichacha.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.security.UserContext;
import com.yichacha.common.util.PinyinUtil;
import com.yichacha.module.category.entity.Category;
import com.yichacha.module.category.mapper.CategoryMapper;
import com.yichacha.module.garment.entity.Garment;
import com.yichacha.module.garment.mapper.GarmentMapper;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import com.yichacha.module.staff.entity.SysUser;
import com.yichacha.module.staff.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 首次启动幂等初始化：
 * - 平台超级管理员：admin / admin123
 * - 演示商户老板：demo_boss / 123456
 * - 演示商户店员：demo_staff / 123456（无权看成本价）
 * - 演示分类与示例服饰数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final CategoryMapper categoryMapper;
    private final GarmentMapper garmentMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${yichacha.seed.enabled:true}")
    private boolean seedEnabled;

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        try {
            UserContext.setIgnoreTenant(true);
            initPlatformAdmin();
            initDemoMerchant();
        } catch (Exception e) {
            log.warn("DataInitializer skipped or failed (ensure DB tables exist): {}", e.getMessage());
        } finally {
            UserContext.clear();
        }
    }

    private void initPlatformAdmin() {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, "admin"));
        if (exists > 0) {
            return;
        }
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setNickname("平台超管");
        admin.setRole(RoleConstant.PLATFORM_ADMIN);
        admin.setStatus("ACTIVE");
        userMapper.insert(admin);
        log.info("Initialized default platform admin: admin / admin123");
    }

    private void initDemoMerchant() {
        Merchant existing = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getCode, "DEMO001"));
        if (existing != null) {
            return;
        }
        Merchant merchant = new Merchant();
        merchant.setName("衣查查示范女装档口");
        merchant.setCode("DEMO001");
        merchant.setContactName("林老板");
        merchant.setContactPhone("13800138000");
        merchant.setAddress("广州十三行新中国大厦 3F-A12");
        merchant.setQuoteFooter("档口现货直发，支持一件代发，报价当日有效");
        merchant.setStatus("ACTIVE");
        merchant.setExpireAt(LocalDateTime.now().plusYears(2));
        merchant.setMaxGarments(2000);
        merchant.setMaxStaff(10);
        merchantMapper.insert(merchant);

        SysUser boss = new SysUser();
        boss.setMerchantId(merchant.getId());
        boss.setUsername("demo_boss");
        boss.setPasswordHash(passwordEncoder.encode("123456"));
        boss.setNickname("林老板");
        boss.setPhone("13800138000");
        boss.setRole(RoleConstant.MERCHANT_OWNER);
        boss.setStatus("ACTIVE");
        userMapper.insert(boss);

        SysUser staff = new SysUser();
        staff.setMerchantId(merchant.getId());
        staff.setUsername("demo_staff");
        staff.setPasswordHash(passwordEncoder.encode("123456"));
        staff.setNickname("小美店员");
        staff.setPhone("13900139000");
        staff.setRole(RoleConstant.MERCHANT_STAFF);
        staff.setStatus("ACTIVE");
        userMapper.insert(staff);

        Category dressCat = insertCategory(merchant.getId(), "连衣裙", 10);
        Category topCat = insertCategory(merchant.getId(), "上衣", 20);
        Category pantsCat = insertCategory(merchant.getId(), "裤装", 30);
        insertCategory(merchant.getId(), "外套", 40);

        insertGarment(merchant.getId(), dressCat.getId(), "YC8801", "法式方领碎花连衣裙",
                "夏", "雪纺+真丝内衬", "奶白,淡黄", "S,M,L",
                "58.00", "98.00", "168.00", "128.00", "[\"爆款\",\"显瘦\"]", "高腰收腹版型，小个子友好");
        insertGarment(merchant.getId(), topCat.getId(), "YC8802", "冰丝针织短袖开衫",
                "夏", "70%粘纤+30%锦纶", "黑色,米白,雾霾蓝", "均码",
                "32.00", "55.00", "99.00", "75.00", "[\"新款\",\"冰丝\"]", "凉感透气，微胖可穿到135斤");
        insertGarment(merchant.getId(), pantsCat.getId(), "YC8803", "高腰垂感天丝阔腿牛仔裤",
                "夏", "100%莱赛尔天丝", "浅蓝,复古蓝", "S,M,L,XL",
                "49.00", "85.00", "149.00", "110.00", "[\"爆款\",\"垂感\"]", "九分/长裤两版，不挑腿型");

        log.info("Initialized demo merchant accounts: demo_boss / 123456 and demo_staff / 123456");
    }

    private Category insertCategory(Long merchantId, String name, int sort) {
        Category c = new Category();
        c.setMerchantId(merchantId);
        c.setName(name);
        c.setSortOrder(sort);
        categoryMapper.insert(c);
        return c;
    }

    private void insertGarment(Long merchantId, Long catId, String styleNo, String name,
                               String season, String fabric, String colors, String sizes,
                               String cost, String wholesale, String retail, String floor,
                               String tagsJson, String remark) {
        Garment g = new Garment();
        g.setMerchantId(merchantId);
        g.setCategoryId(catId);
        g.setStyleNo(styleNo);
        g.setName(name);
        g.setPinyin(PinyinUtil.toInitials(name + styleNo));
        g.setSeason(season);
        g.setFabric(fabric);
        g.setColors(colors);
        g.setSizes(sizes);
        g.setPricingMode("UNIFIED");
        g.setCostPrice(new BigDecimal(cost));
        g.setWholesalePrice(new BigDecimal(wholesale));
        g.setRetailPrice(new BigDecimal(retail));
        g.setFloorPrice(new BigDecimal(floor));
        g.setTagsJson(tagsJson);
        g.setImagesJson("[]");
        g.setRemark(remark);
        g.setStatus("ON_SALE");
        garmentMapper.insert(g);
    }
}
