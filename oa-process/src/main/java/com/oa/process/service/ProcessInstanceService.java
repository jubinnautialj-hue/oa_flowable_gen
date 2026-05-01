package com.oa.process.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.runtime.ProcessInstanceQuery;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessInstanceService {

    private final RuntimeService runtimeService;

    public ProcessInstance start(String processDefinitionKey, String businessKey, Map<String, Object> variables, String starterId) {
        if (variables == null) {
            variables = new HashMap<>();
        }
        if (starterId != null) {
            variables.put("starterId", starterId);
        }

        ProcessInstance instance;
        if (businessKey != null) {
            instance = runtimeService.startProcessInstanceByKey(processDefinitionKey, businessKey, variables);
        } else {
            instance = runtimeService.startProcessInstanceByKey(processDefinitionKey, variables);
        }

        log.info("启动流程实例: processDefinitionKey={}, instanceId={}", processDefinitionKey, instance.getId());
        return instance;
    }

    public List<Map<String, Object>> list(String starterId, Integer pageNum, Integer pageSize) {
        ProcessInstanceQuery query = runtimeService.createProcessInstanceQuery()
                .orderByProcessInstanceStartTime().desc();

        if (starterId != null) {
            query.variableValueEquals("starterId", starterId);
        }

        List<ProcessInstance> instances;
        if (pageNum != null && pageSize != null) {
            int firstResult = (pageNum - 1) * pageSize;
            instances = query.listPage(firstResult, pageSize);
        } else {
            instances = query.list();
        }

        return instances.stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getById(String id) {
        ProcessInstance instance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(id)
                .singleResult();
        if (instance == null) {
            return null;
        }
        return convertToMap(instance);
    }

    public void delete(String id, String reason) {
        runtimeService.deleteProcessInstance(id, reason);
        log.info("删除流程实例: id={}, reason={}", id, reason);
    }

    public long count(String starterId) {
        ProcessInstanceQuery query = runtimeService.createProcessInstanceQuery();
        if (starterId != null) {
            query.variableValueEquals("starterId", starterId);
        }
        return query.count();
    }

    private Map<String, Object> convertToMap(ProcessInstance instance) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", instance.getId());
        map.put("processDefinitionId", instance.getProcessDefinitionId());
        map.put("processDefinitionKey", instance.getProcessDefinitionKey());
        map.put("processDefinitionName", instance.getProcessDefinitionName());
        map.put("businessKey", instance.getBusinessKey());
        map.put("startTime", instance.getStartTime());
        map.put("startUserId", instance.getStartUserId());
        map.put("suspended", instance.isSuspended());
        map.put("ended", instance.isEnded());
        return map;
    }
}
