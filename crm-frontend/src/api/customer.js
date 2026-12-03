import request from './request'

export const listCustomers = (params) => request.get('/customers', { params })
export const getCustomer = (id) => request.get(`/customers/${id}`)
export const createCustomer = (data) => request.post('/customers', data)
export const updateCustomer = (id, data) => request.put(`/customers/${id}`, data)
export const deleteCustomer = (id) => request.delete(`/customers/${id}`)
export const listFollows = (id) => request.get(`/customers/${id}/follows`)
export const addFollow = (id, data) => request.post(`/customers/${id}/follows`, data)
export const transferCustomers = (data) => request.put('/customers/transfer', data)
export const transferLogs = () => request.get('/customers/transfer-logs')
export const departedOwners = () => request.get('/customers/departed-owners')
export const customerOptions = () => request.get('/customers/options')
