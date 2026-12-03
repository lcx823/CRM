import request from './request'

export const listServices = (params) => request.get('/services', { params })
export const getService = (id) => request.get(`/services/${id}`)
export const createService = (data) => request.post('/services', data)
export const assignService = (id, data) => request.put(`/services/${id}/assign`, data)
export const processService = (id, data) => request.put(`/services/${id}/process`, data)
export const archiveService = (id, data) => request.put(`/services/${id}/archive`, data)
export const serviceLogs = (id) => request.get(`/services/${id}/logs`)
