package com.oa.process.controller;

import com.oa.common.result.Result;
import com.oa.process.service.ProcessDefinitionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "流程定义接口")
@RestController
@RequestMapping("/definition")
@RequiredArgsConstructor
public class ProcessDefinitionController {

    private final ProcessDefinitionService processDefinitionService;

    @Operation(summary = "获取流程定义列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false, name = "pageNum") Integer pageNum,
            @RequestParam(required = false, name = "pageSize") Integer pageSize) {
        List<Map<String, Object>> list = processDefinitionService.list(pageNum, pageSize);
        long total = processDefinitionService.count();
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.success(result);
    }

    @Operation(summary = "获取流程定义详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable(name = "id") String id) {
        Map<String, Object> definition = processDefinitionService.getById(id);
        return Result.success(definition);
    }

    @Operation(summary = "激活流程定义")
    @PostMapping("/activate/{id}")
    public Result<Void> activate(@PathVariable(name = "id") String id) {
        processDefinitionService.activate(id);
        return Result.success();
    }

    @Operation(summary = "挂起流程定义")
    @PostMapping("/suspend/{id}")
    public Result<Void> suspend(@PathVariable(name = "id") String id) {
        processDefinitionService.suspend(id);
        return Result.success();
    }
}
