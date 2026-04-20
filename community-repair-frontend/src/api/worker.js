import request from '../utils/request'

export const workerAPI = {
  // 获取维修工的报修记录
  getRepairsByWorker(workerId) {
    return request.get(`/repairs/worker/${workerId}`)
  },

  // 开始维修 - 不期望返回完整对象
  startRepair(repairId, workerId) {
    return request.post(`/repairs/${repairId}/start`, null, {
      params: { workerId }
    })
  },

  // 完成维修 - 不期望返回完整对象
  completeRepair(repairId, workerId, remark) {
    return request.post(`/repairs/${repairId}/complete`, null, {
      params: { workerId, remark }
    })
  }
}
