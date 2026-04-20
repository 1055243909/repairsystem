import request from '../utils/request'

export const userAPI = {
    getUsersByRole(role) {
        return request({
            url: `/users/role/${role}`,
            method: 'get'
        })
    },

    getAllWorkers() {
        return request({
            url: '/users/workers',
            method: 'get'
        })
    }
}
