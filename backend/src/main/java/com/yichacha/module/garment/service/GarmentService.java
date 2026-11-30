package com.yichacha.module.garment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yichacha.common.api.PageResult;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.UserContext;
import com.yichacha.common.util.PinyinUtil;
import com.yichacha.module.category.entity.Category;
import com.yichacha.module.category.mapper.CategoryMapper;
import com.yichacha.module.garment.dto.GarmentRequest;
import com.yichacha.module.garment.dto.GarmentSkuDTO;
import com.yichacha.module.garment.dto.GarmentVO;
import com.yichacha.module.garment.entity.Garment;
import com.yichacha.module.garment.entity.GarmentSku;
import com.yichacha.module.garment.mapper.GarmentMapper;
import com.yichacha.module.garment.mapper.GarmentSkuMapper;
import com.yichacha.module.merchant.entity.Merchant;
import com.yichacha.module.merchant.mapper.MerchantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GarmentService {

    private final GarmentMapper garmentMapper;
    private final GarmentSkuMapper skuMapper;
    private final CategoryMapper categoryMapper;
    private final MerchantMapper merchantMapper;
    private final ObjectMapper objectMapper;

    public PageResult<GarmentVO> search(long page, long size, String keyword, Long categoryId, String season, String status) {
        LambdaQueryWrapper<Garment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Garment::getStyleNo, kw)
                    .or().like(Garment::getName, kw)
                    .or().like(Garment::getPinyin, kw.toLowerCase())
                    .or().eq(Garment::getBarcode, kw)
                    .or().like(Garment::getColors, kw)
                    .or().like(Garment::getTagsJson, kw));
        }
        if (categoryId != null) {
            wrapper.eq(Garment::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(season)) {
            wrapper.eq(Garment::getSeason, season);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Garment::getStatus, status);
        }
        wrapper.orderByDesc(Garment::getUpdatedAt).orderByDesc(Garment::getId);

        Page<Garment> pageData = garmentMapper.selectPage(new Page<>(page, size), wrapper);
        List<Garment> records = pageData.getRecords();
        if (records.isEmpty()) {
            return PageResult.of(pageData.getTotal(), pageData.getCurrent(), pageData.getSize(), List.of());
        }

        Map<Long, String> catNames = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        List<Long> garmentIds = records.stream().map(Garment::getId).toList();
        Map<Long, List<GarmentSku>> skuMap = skuMapper.selectList(
                new LambdaQueryWrapper<GarmentSku>().in(GarmentSku::getGarmentId, garmentIds)
        ).stream().collect(Collectors.groupingBy(GarmentSku::getGarmentId));

        boolean maskCost = UserContext.isMerchantStaff();
        List<GarmentVO> voList = records.stream()
                .map(g -> toVO(g, catNames.get(g.getCategoryId()), skuMap.getOrDefault(g.getId(), List.of()), maskCost))
                .toList();

        return PageResult.of(pageData.getTotal(), pageData.getCurrent(), pageData.getSize(), voList);
    }

    public GarmentVO getDetail(Long id) {
        Garment g = garmentMapper.selectById(id);
        if (g == null) {
            throw new BusinessException(404, "服饰不存在");
        }
        String catName = null;
        if (g.getCategoryId() != null) {
            Category c = categoryMapper.selectById(g.getCategoryId());
            if (c != null) catName = c.getName();
        }
        List<GarmentSku> skus = skuMapper.selectList(new LambdaQueryWrapper<GarmentSku>()
                .eq(GarmentSku::getGarmentId, g.getId()));
        return toVO(g, catName, skus, UserContext.isMerchantStaff());
    }

    public GarmentVO getLatestForCopy() {
        Garment latest = garmentMapper.selectOne(new LambdaQueryWrapper<Garment>()
                .orderByDesc(Garment::getId)
                .last("LIMIT 1"));
        if (latest == null) {
            return null;
        }
        return toVO(latest, null, List.of(), UserContext.isMerchantStaff());
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentVO create(GarmentRequest req) {
        Long merchantId = UserContext.requireMerchantId();
        Merchant merchant = merchantMapper.selectById(merchantId);
        long currentCount = garmentMapper.selectCount(null);
        if (merchant != null && merchant.getMaxGarments() != null && currentCount >= merchant.getMaxGarments()) {
            throw new BusinessException("已达套餐服饰录入上限（" + merchant.getMaxGarments() + "款），请联系平台扩容");
        }

        Garment garment = new Garment();
        applyRequest(garment, req, UserContext.isMerchantStaff());
        garmentMapper.insert(garment);

        saveSkus(garment.getId(), req.getSkus());
        return getDetail(garment.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentVO update(Long id, GarmentRequest req) {
        Garment garment = garmentMapper.selectById(id);
        if (garment == null) {
            throw new BusinessException(404, "服饰不存在");
        }
        applyRequest(garment, req, UserContext.isMerchantStaff());
        garmentMapper.updateById(garment);

        if (req.getSkus() != null) {
            skuMapper.delete(new LambdaQueryWrapper<GarmentSku>().eq(GarmentSku::getGarmentId, id));
            saveSkus(id, req.getSkus());
        }
        return getDetail(id);
    }

    public void updateStatus(Long id, String status) {
        Garment garment = garmentMapper.selectById(id);
        if (garment == null) {
            throw new BusinessException(404, "服饰不存在");
        }
        if (!"ON_SALE".equals(status) && !"OFF_SALE".equals(status)) {
            throw new BusinessException("状态仅支持 ON_SALE 或 OFF_SALE");
        }
        garment.setStatus(status);
        garmentMapper.updateById(garment);
    }

    public void delete(Long id) {
        garmentMapper.deleteById(id);
    }

    private void applyRequest(Garment g, GarmentRequest req, boolean isStaff) {
        g.setCategoryId(req.getCategoryId());
        g.setStyleNo(req.getStyleNo().trim());
        g.setName(req.getName().trim());
        g.setPinyin(PinyinUtil.toInitials(req.getName() + req.getStyleNo()));
        g.setBarcode(StringUtils.hasText(req.getBarcode()) ? req.getBarcode().trim() : null);
        g.setSeason(req.getSeason());
        g.setFabric(req.getFabric());
        g.setColors(req.getColors());
        g.setSizes(req.getSizes());

        List<String> images = req.getImages() != null ? req.getImages() : List.of();
        String cover = StringUtils.hasText(req.getCoverImage())
                ? req.getCoverImage()
                : (!images.isEmpty() ? images.get(0) : null);
        g.setCoverImage(cover);
        g.setImagesJson(toJson(images));
        g.setTagsJson(toJson(req.getTags() != null ? req.getTags() : List.of()));

        g.setPricingMode(StringUtils.hasText(req.getPricingMode()) ? req.getPricingMode() : "UNIFIED");
        if (!isStaff) {
            g.setCostPrice(req.getCostPrice());
        }
        g.setWholesalePrice(req.getWholesalePrice());
        g.setRetailPrice(req.getRetailPrice());
        g.setFloorPrice(req.getFloorPrice());
        g.setRemark(req.getRemark());
        g.setStatus(StringUtils.hasText(req.getStatus()) ? req.getStatus() : "ON_SALE");
    }

    private void saveSkus(Long garmentId, List<GarmentSkuDTO> skuDTOs) {
        if (CollectionUtils.isEmpty(skuDTOs)) {
            return;
        }
        for (GarmentSkuDTO dto : skuDTOs) {
            GarmentSku sku = new GarmentSku();
            sku.setGarmentId(garmentId);
            sku.setSkuCode(dto.getSkuCode());
            sku.setColor(dto.getColor());
            sku.setSize(dto.getSize());
            sku.setCostPrice(dto.getCostPrice());
            sku.setWholesalePrice(dto.getWholesalePrice());
            sku.setRetailPrice(dto.getRetailPrice());
            sku.setFloorPrice(dto.getFloorPrice());
            sku.setStock(dto.getStock() != null ? dto.getStock() : 0);
            sku.setStatus("ACTIVE");
            skuMapper.insert(sku);
        }
    }

    private GarmentVO toVO(Garment g, String catName, List<GarmentSku> skus, boolean maskCost) {
        GarmentVO vo = new GarmentVO();
        vo.setId(g.getId());
        vo.setCategoryId(g.getCategoryId());
        vo.setCategoryName(catName);
        vo.setStyleNo(g.getStyleNo());
        vo.setName(g.getName());
        vo.setPinyin(g.getPinyin());
        vo.setBarcode(g.getBarcode());
        vo.setSeason(g.getSeason());
        vo.setFabric(g.getFabric());
        vo.setColors(g.getColors());
        vo.setSizes(g.getSizes());
        vo.setCoverImage(g.getCoverImage());
        vo.setImages(fromJsonList(g.getImagesJson()));
        vo.setTags(fromJsonList(g.getTagsJson()));
        vo.setPricingMode(g.getPricingMode());
        vo.setCostPrice(maskCost ? null : g.getCostPrice());
        vo.setWholesalePrice(g.getWholesalePrice());
        vo.setRetailPrice(g.getRetailPrice());
        vo.setFloorPrice(g.getFloorPrice());
        vo.setRemark(g.getRemark());
        vo.setStatus(g.getStatus());
        vo.setCreatedAt(g.getCreatedAt());
        vo.setUpdatedAt(g.getUpdatedAt());

        List<GarmentSkuDTO> skuList = skus.stream().map(s -> {
            GarmentSkuDTO dto = new GarmentSkuDTO();
            dto.setId(s.getId());
            dto.setSkuCode(s.getSkuCode());
            dto.setColor(s.getColor());
            dto.setSize(s.getSize());
            dto.setCostPrice(maskCost ? null : s.getCostPrice());
            dto.setWholesalePrice(s.getWholesalePrice());
            dto.setRetailPrice(s.getRetailPrice());
            dto.setFloorPrice(s.getFloorPrice());
            dto.setStock(s.getStock());
            return dto;
        }).toList();
        vo.setSkus(skuList);
        return vo;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> fromJsonList(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}
