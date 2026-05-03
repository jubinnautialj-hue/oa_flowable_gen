package com.oa.process.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessDefinitionService {

    private final RepositoryService repositoryService;

    @Transactional
    public Deployment deploy(String name, String bpmnXml) {
        Deployment deployment = repositoryService.createDeployment()
                .name(name)
                .addString(name + ".bpmn20.xml", bpmnXml)
                .deploy();
        log.info("部署流程定义: name={}, deploymentId={}", name, deployment.getId());
        return deployment;
    }

    public List<Map<String, Object>> list(Integer pageNum, Integer pageSize) {
        ProcessDefinitionQuery query = repositoryService.createProcessDefinitionQuery()
                .orderByProcessDefinitionVersion().desc();

        List<ProcessDefinition> processDefinitions;
        if (pageNum != null && pageSize != null) {
            int firstResult = (pageNum - 1) * pageSize;
            processDefinitions = query.listPage(firstResult, pageSize);
        } else {
            processDefinitions = query.list();
        }

        return processDefinitions.stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getById(String id) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(id)
                .singleResult();
        if (processDefinition == null) {
            return null;
        }
        return convertToMap(processDefinition);
    }

    public void activate(String id) {
        repositoryService.activateProcessDefinitionById(id, true, null);
        log.info("激活流程定义: {}", id);
    }

    public void suspend(String id) {
        repositoryService.suspendProcessDefinitionById(id, true, null);
        log.info("挂起流程定义: {}", id);
    }

    public long count() {
        return repositoryService.createProcessDefinitionQuery().count();
    }

    private Map<String, Object> convertToMap(ProcessDefinition pd) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", pd.getId());
        map.put("key", pd.getKey());
        map.put("name", pd.getName());
        map.put("version", pd.getVersion());
        map.put("deploymentId", pd.getDeploymentId());
        map.put("suspended", pd.isSuspended());
        map.put("category", pd.getCategory());
        map.put("description", pd.getDescription());
        return map;
    }
}
