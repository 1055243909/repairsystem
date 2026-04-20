import request from '../utils/request'

export const repairAPI = {
  // 创建报修 - 使用URL参数传递residentId
  createRepair(repairData, residentId) {
    return request.post('/repairs', repairData, {
      params: { residentId }
    })
  },

  // 获取居民的报修记录
  getRepairsByResident(residentId) {
    return request.get(`/repairs/resident/${residentId}`)
  },

  // 获取报修详情
  getRepairById(id) {
    return request.get(`/repairs/${id}`)
  }
}
