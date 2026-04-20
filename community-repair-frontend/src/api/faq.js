import request from '../utils/request'

export const faqAPI = {
  getActiveFaqs() {
    return request.get('/faqs/active')
  },

  getAllFaqs() {
    return request.get('/faqs/admin/all')
  },

  createFaq(payload) {
    return request.post('/faqs', payload)
  },

  updateFaq(id, payload) {
    return request.put(`/faqs/${id}`, payload)
  },

  deleteFaq(id, operatorId) {
    return request.delete(`/faqs/${id}?operatorId=${operatorId}`)
  }
}

