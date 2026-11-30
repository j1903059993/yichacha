package com.yichacha.module.category.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yichacha.common.api.Result;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.exception.BusinessException;
import com.yichacha.common.security.RequireRole;
import com.yichacha.module.category.dto.CategoryRequest;
import com.yichacha.module.category.entity.Category;
import com.yichacha.module.category.mapper.CategoryMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服饰分类接口：所有查询/写入自动受 MyBatis-Plus TenantLineInnerInterceptor 按 merchant_id 隔离
 */
@RestController
@RequestMapping("/api/merchant/categories")
@RequireRole({RoleConstant.MERCHANT_OWNER, RoleConstant.MERCHANT_STAFF})
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryMapper categoryMapper;

    @GetMapping
    public Result<List<Category>> list() {
        List<Category> list = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId));
        return Result.ok(list);
    }

    @PostMapping
    public Result<Category> create(@Valid @RequestBody CategoryRequest req) {
        Category cat = new Category();
        cat.setName(req.getName().trim());
        cat.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        categoryMapper.insert(cat);
        return Result.ok(cat);
    }

    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) {
        Category cat = categoryMapper.selectById(id);
        if (cat == null) {
            throw new BusinessException(404, "分类不存在");
        }
        cat.setName(req.getName().trim());
        if (req.getSortOrder() != null) {
            cat.setSortOrder(req.getSortOrder());
        }
        categoryMapper.updateById(cat);
        return Result.ok(cat);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.ok();
    }
}
