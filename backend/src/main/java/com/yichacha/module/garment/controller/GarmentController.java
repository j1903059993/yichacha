package com.yichacha.module.garment.controller;

import com.yichacha.common.api.PageResult;
import com.yichacha.common.api.Result;
import com.yichacha.common.api.RoleConstant;
import com.yichacha.common.security.RequireRole;
import com.yichacha.module.garment.dto.GarmentRequest;
import com.yichacha.module.garment.dto.GarmentVO;
import com.yichacha.module.garment.service.GarmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/merchant/garments")
@RequireRole({RoleConstant.MERCHANT_OWNER, RoleConstant.MERCHANT_STAFF})
@RequiredArgsConstructor
public class GarmentController {

    private final GarmentService garmentService;

    @GetMapping
    public Result<PageResult<GarmentVO>> search(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String status) {
        return Result.ok(garmentService.search(page, size, keyword, categoryId, season, status));
    }

    @GetMapping("/latest")
    public Result<GarmentVO> latest() {
        return Result.ok(garmentService.getLatestForCopy());
    }

    @GetMapping("/{id}")
    public Result<GarmentVO> detail(@PathVariable Long id) {
        return Result.ok(garmentService.getDetail(id));
    }

    @PostMapping
    public Result<GarmentVO> create(@Valid @RequestBody GarmentRequest req) {
        return Result.ok(garmentService.create(req));
    }

    @PutMapping("/{id}")
    public Result<GarmentVO> update(@PathVariable Long id, @Valid @RequestBody GarmentRequest req) {
        return Result.ok(garmentService.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        garmentService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        garmentService.delete(id);
        return Result.ok();
    }
}
