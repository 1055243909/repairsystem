import request from '../utils/request'

export const adminAPI = {
  // 获取所有报修记录
  getAllRepairs() {
    return request.get('/repairs/admin/all')
  },

  // 获取所有维修工
  getAllWorkers() {
    return request.get('/admin/workers')
  },

  // 批准报修
  approveRepair(repairId, workerId, remark) {
    return request.post(`/repairs/${repairId}/approve`, null, {
      params: { workerId, remark }
    })
  },

  // 拒绝报修
  rejectRepair(repairId, remark) {
    return request.post(`/repairs/${repairId}/reject`, null, {
      params: { remark }
    })
  },

  // 获取报修统计
  getRepairStats() {
    return request.get('/repairs/admin/stats')
  },

  // 删除报修记录
  deleteRepair(repairId) {
    return request.delete(`/repairs/${repairId}`)
  }
}
