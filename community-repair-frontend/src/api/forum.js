import request from '../utils/request'

export const forumAPI = {
  // 获取论坛审核开关状态
  getReviewSetting() {
    return request.get('/forums/review-setting')
  },

  // 更新论坛审核开关（仅管理员）
  updateReviewSetting(payload) {
    return request.put('/forums/review-setting', payload)
  },

  // 获取公开帖子（分页/搜索）
  getPublicPosts(params = {}) {
    return request.get('/forums/public', { params })
  },

  // 获取管理员可见的全部帖子（分页/搜索）
  async getAllPosts(params = {}) {
    try {
      return await request.get('/forums/admin/all', { params })
    } catch (error) {
      // 兼容旧后端路径：先尝试 /forums/all，再降级为公开帖子接口
      if (error?.response?.status === 404) {
        try {
          return await request.get('/forums/all', { params })
        } catch (legacyError) {
          if (legacyError?.response?.status === 404) {
            return request.get('/forums/public', { params })
          }
          throw legacyError
        }
      }
      throw error
    }
  },

  // 获取某个用户的帖子
  getPostsByUser(userId) {
    return request.get(`/forums/user/${userId}`)
  },

  // 获取帖子详情
  getPostById(id, userId) {
    return request.get(`/forums/${id}`, { params: userId ? { userId } : {} })
  },

  // 创建帖子
  createPost(postData) {
    return request.post('/forums', postData)
  },

  // 更新帖子
  updatePost(id, postData) {
    return request.put(`/forums/${id}`, postData)
  },

  // 审核帖子
  reviewPost(id, postData) {
    return request.patch(`/forums/${id}/review`, postData)
  },

  // 删除帖子
  deletePost(id, userId) {
    return request.delete(`/forums/${id}?userId=${userId}`)
  },

  // 评论/回复
  addComment(id, commentData) {
    return request.post(`/forums/${id}/comments`, commentData)
  },

  // 点赞/取消点赞
  toggleLike(id, userId) {
    return request.post(`/forums/${id}/like`, { userId })
  },

  // 收藏/取消收藏
  toggleFavorite(id, userId) {
    return request.post(`/forums/${id}/favorite`, { userId })
  },

  // 置顶/取消置顶
  togglePinned(id, payload) {
    return request.patch(`/forums/${id}/pin`, payload)
  },

  // 显示/隐藏
  toggleVisible(id, payload) {
    return request.patch(`/forums/${id}/visibility`, payload)
  }
}

