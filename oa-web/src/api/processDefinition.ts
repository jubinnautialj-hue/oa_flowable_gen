import request from '@/utils/request'

export function getProcessDefinitionList(params?: { pageNum?: number; pageSize?: number }) {
  return request({
    url: '/api/process/definition/list',
    method: 'get',
    params
  })
}

export function getProcessDefinitionById(id: string) {
  return request({
    url: `/api/process/definition/${id}`,
    method: 'get'
  })
}

export function activateProcessDefinition(id: string) {
  return request({
    url: `/api/process/definition/activate/${id}`,
    method: 'post'
  })
}

export function suspendProcessDefinition(id: string) {
  return request({
    url: `/api/process/definition/suspend/${id}`,
    method: 'post'
  })
}

export function deployProcessDefinition(data: { name: string; bpmnXml: string }) {
  return request({
    url: '/api/process/definition/deploy',
    method: 'post',
    data
  })
}

export function deleteDeployment(deploymentId: string) {
  return request({
    url: `/api/process/definition/deployment/${deploymentId}`,
    method: 'delete'
  })
}
