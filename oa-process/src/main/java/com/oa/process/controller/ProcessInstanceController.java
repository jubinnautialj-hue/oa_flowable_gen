package com.oa.process.controller;

import com.oa.common.result.Result;
import com.oa.process.service.ProcessInstanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "流程实例接口")
@RestController
@RequestMapping("/api/process/instance")
@RequiredArgsConstructor
public class ProcessInstanceController {

    private final ProcessInstanceService processInstanceService;

    @Operation(summary = "启动流程实例")
    @PostMapping("/start")
    public Result<Map<String, Object>> start(
            @RequestParam String processDefinitionKey,
            @RequestParam(required = false) String businessKey,
            @RequestHeader("X-User-Id") String userId,
            @RequestBody(required = false) Map<String, Object> variables) {
        ProcessInstance instance = processInstanceService.start(processDefinitionKey, businessKey, variables, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("id", instance.getId());
        result.put("processDefinitionId", instance.getProcessDefinitionId());
        result.put("processDefinitionKey", instance.getProcessDefinitionKey());
        result.put("businessKey", instance.getBusinessKey());
        return Result.success(result);
    }

    @Operation(summary = "获取流程实例列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        List<Map<String, Object>> list = processInstanceService.list(userId, pageNum, pageSize);
        long total = processInstanceService.count(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.success(result);
    }

    @Operation(summary = "获取流程实例详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable String id) {
        Map<String, Object> instance = processInstanceService.getById(id);
        return Result.success(instance);
    }

    @Operation(summary = "删除流程实例")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id, @RequestParam(required = false) String reason) {
        processInstanceService.delete(id, reason != null ? reason : "手动删除");
        return Result.success();
    }
}
