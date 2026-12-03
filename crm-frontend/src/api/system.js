import request from './request'

export const listUsers = (params) => request.get('/users', { params })
export const userOptions = () => request.get('/users/options')
export const createUser = (data) => request.post('/users', data)
export const updateUser = (id, data) => request.put(`/users/${id}`, data)
export const updateUserStatus = (id, status) => request.put(`/users/${id}/status`, null, { params: { status } })
export const deleteUser = (id) => request.delete(`/users/${id}`)

export const listRoles = () => request.get('/roles')
export const roleOptions = () => request.get('/roles/options')
export const listPermissions = () => request.get('/permissions')
export const updateRolePermissions = (id, permissionIds) =>
  request.put(`/roles/${id}/permissions`, { permissionIds })

export const listDicts = (params) => request.get('/dicts', { params })
export const groupedDicts = () => request.get('/dicts/grouped')
export const createDict = (data) => request.post('/dicts', data)
export const updateDict = (id, data) => request.put(`/dicts/${id}`, data)
export const deleteDict = (id) => request.delete(`/dicts/${id}`)
