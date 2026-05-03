package com.oa.process.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowableTaskService {

    private final TaskService taskService;
    private final HistoryService historyService;

    public List<Map<String, Object>> getTodoTasks(String assignee, Integer pageNum, Integer pageSize) {
        TaskQuery query = taskService.createTaskQuery()
                .taskAssignee(assignee)
                .orderByTaskCreateTime().desc();

        List<Task> tasks;
        if (pageNum != null && pageSize != null) {
            int firstResult = (pageNum - 1) * pageSize;
            tasks = query.listPage(firstResult, pageSize);
        } else {
            tasks = query.list();
        }

        return tasks.stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getCandidateTasks(String candidateUser, Integer pageNum, Integer pageSize) {
        TaskQuery query = taskService.createTaskQuery()
                .taskCandidateUser(candidateUser)
                .orderByTaskCreateTime().desc();

        List<Task> tasks;
        if (pageNum != null && pageSize != null) {
            int firstResult = (pageNum - 1) * pageSize;
            tasks = query.listPage(firstResult, pageSize);
        } else {
            tasks = query.list();
        }

        return tasks.stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getById(String id) {
        Task task = taskService.createTaskQuery()
                .taskId(id)
                .singleResult();
        if (task == null) {
            return null;
        }
        return convertToMap(task);
    }

    public void claim(String taskId, String userId) {
        taskService.claim(taskId, userId);
        log.info("用户 {} 认领任务 {}", userId, taskId);
    }

    public void complete(String taskId, String userId, Map<String, Object> variables) {
        if (variables == null) {
            variables = new HashMap<>();
        }
        taskService.complete(taskId, variables);
        log.info("用户 {} 完成任务 {}", userId, taskId);
    }

    public void delegate(String taskId, String userId, String assignee) {
        taskService.delegateTask(taskId, assignee);
        log.info("用户 {} 委派任务 {} 给 {}", userId, taskId, assignee);
    }

    public void transfer(String taskId, String userId, String assignee) {
        taskService.setAssignee(taskId, assignee);
        log.info("用户 {} 转办任务 {} 给 {}", userId, taskId, assignee);
    }

    public long countTodoTasks(String assignee) {
        return taskService.createTaskQuery()
                .taskAssignee(assignee)
                .count();
    }

    public long countCandidateTasks(String candidateUser) {
        return taskService.createTaskQuery()
                .taskCandidateUser(candidateUser)
                .count();
    }

    public List<Map<String, Object>> getDoneTasks(String assignee, Integer pageNum, Integer pageSize) {
        HistoricTaskInstanceQuery query = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(assignee)
                .finished()
                .orderByHistoricTaskInstanceEndTime().desc();

        List<HistoricTaskInstance> tasks;
        if (pageNum != null && pageSize != null) {
            int firstResult = (pageNum - 1) * pageSize;
            tasks = query.listPage(firstResult, pageSize);
        } else {
            tasks = query.list();
        }

        return tasks.stream()
                .map(this::convertHistoricTaskToMap)
                .collect(Collectors.toList());
    }

    public long countDoneTasks(String assignee) {
        return historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(assignee)
                .finished()
                .count();
    }

    private Map<String, Object> convertHistoricTaskToMap(HistoricTaskInstance task) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", task.getId());
        map.put("name", task.getName());
        map.put("description", task.getDescription());
        map.put("assignee", task.getAssignee());
        map.put("owner", task.getOwner());
        map.put("createTime", task.getCreateTime());
        map.put("dueDate", task.getDueDate());
        map.put("endTime", task.getEndTime());
        map.put("completeTime", task.getEndTime());
        map.put("priority", task.getPriority());
        map.put("processDefinitionId", task.getProcessDefinitionId());
        map.put("processInstanceId", task.getProcessInstanceId());
        map.put("category", task.getCategory());
        map.put("formKey", task.getFormKey());
        map.put("deleteReason", task.getDeleteReason());
        map.put("durationInMillis", task.getDurationInMillis());
        return map;
    }

    private Map<String, Object> convertToMap(Task task) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", task.getId());
        map.put("name", task.getName());
        map.put("description", task.getDescription());
        map.put("assignee", task.getAssignee());
        map.put("owner", task.getOwner());
        map.put("delegationState", task.getDelegationState());
        map.put("createTime", task.getCreateTime());
        map.put("dueDate", task.getDueDate());
        map.put("priority", task.getPriority());
        map.put("suspended", task.isSuspended());
        map.put("processDefinitionId", task.getProcessDefinitionId());
        map.put("processInstanceId", task.getProcessInstanceId());
        map.put("category", task.getCategory());
        map.put("formKey", task.getFormKey());
        return map;
    }
}
