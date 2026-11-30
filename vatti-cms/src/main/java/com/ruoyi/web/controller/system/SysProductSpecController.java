package com.ruoyi.web.controller.system;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.SysProductSpec;
import com.ruoyi.system.service.ISysProductSpecService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/productSpec")
public class SysProductSpecController {

    @Autowired
    private ISysProductSpecService specService;

    @GetMapping("/list")
    public R<List<SysProductSpec>> list(SysProductSpec spec) {
        List<SysProductSpec> list = specService.selectSpecList(spec);
        return R.ok(list);
    }

    @Anonymous
    @GetMapping("/product/{productId}")
    public R<List<SysProductSpec>> getByProductId(@PathVariable Long productId) {
        List<SysProductSpec> list = specService.selectSpecByProductId(productId);
        return R.ok(list);
    }

    @GetMapping("/{specId}")
    public R<SysProductSpec> getInfo(@PathVariable Long specId) {
        return R.ok(specService.selectSpecById(specId));
    }

    @PostMapping
    public R<Integer> add(@RequestBody SysProductSpec spec) {
        return R.ok(specService.insertSpec(spec));
    }

    @PutMapping
    public R<Integer> edit(@RequestBody SysProductSpec spec) {
        return R.ok(specService.updateSpec(spec));
    }

    @DeleteMapping("/{specId}")
    public R<Integer> remove(@PathVariable Long specId) {
        return R.ok(specService.deleteSpecById(specId));
    }

    @DeleteMapping("/product/{productId}")
    public R<Integer> removeByProductId(@PathVariable Long productId) {
        return R.ok(specService.deleteSpecByProductId(productId));
    }
}