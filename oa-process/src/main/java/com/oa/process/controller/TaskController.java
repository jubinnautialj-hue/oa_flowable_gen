package com.oa.process.controller;

import com.oa.common.result.Result;
import com.oa.process.service.FlowableTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "任务接口")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final FlowableTaskService flowableTaskService;

    @Operation(summary = "获取待办任务")
    @GetMapping("/todo")
    public Result<Map<String, Object>> getTodoTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false, name = "pageNum") Integer pageNum,
            @RequestParam(required = false, name = "pageSize") Integer pageSize) {
        List<Map<String, Object>> list = flowableTaskService.getTodoTasks(userId, pageNum, pageSize);
        long total = flowableTaskService.countTodoTasks(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.success(result);
    }

    @Operation(summary = "获取候选任务")
    @GetMapping("/candidate")
    public Result<Map<String, Object>> getCandidateTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false, name = "pageNum") Integer pageNum,
            @RequestParam(required = false, name = "pageSize") Integer pageSize) {
        List<Map<String, Object>> list = flowableTaskService.getCandidateTasks(userId, pageNum, pageSize);
        long total = flowableTaskService.countCandidateTasks(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.success(result);
    }

    @Operation(summary = "获取任务详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable(name = "id") String id) {
        Map<String, Object> task = flowableTaskService.getById(id);
        return Result.success(task);
    }

    @Operation(summary = "认领任务")
    @PostMapping("/claim/{id}")
    public Result<Void> claim(@PathVariable(name = "id") String id, @RequestHeader("X-User-Id") String userId) {
        flowableTaskService.claim(id, userId);
        return Result.success();
    }

    @Operation(summary = "完成任务")
    @PostMapping("/complete/{id}")
    public Result<Void> complete(
            @PathVariable(name = "id") String id,
            @RequestHeader("X-User-Id") String userId,
            @RequestBody(required = false) Map<String, Object> variables) {
        flowableTaskService.complete(id, userId, variables);
        return Result.success();
    }

    @Operation(summary = "委派任务")
    @PostMapping("/delegate/{id}")
    public Result<Void> delegate(
            @PathVariable(name = "id") String id,
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(name = "assignee") String assignee) {
        flowableTaskService.delegate(id, userId, assignee);
        return Result.success();
    }

    @Operation(summary = "转办任务")
    @PostMapping("/transfer/{id}")
    public Result<Void> transfer(
            @PathVariable(name = "id") String id,
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(name = "assignee") String assignee) {
        flowableTaskService.transfer(id, userId, assignee);
        return Result.success();
    }

    @Operation(summary = "获取已办任务")
    @GetMapping("/done")
    public Result<Map<String, Object>> getDoneTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false, name = "pageNum") Integer pageNum,
            @RequestParam(required = false, name = "pageSize") Integer pageSize) {
        List<Map<String, Object>> list = flowableTaskService.getDoneTasks(userId, pageNum, pageSize);
        long total = flowableTaskService.countDoneTasks(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.success(result);
    }
}
