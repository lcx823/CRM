import request from './request'

export const listOpportunities = (params) => request.get('/opportunities', { params })
export const createOpportunity = (data) => request.post('/opportunities', data)
export const updateOpportunity = (id, data) => request.put(`/opportunities/${id}`, data)
export const updateOpportunityStage = (id, stage) => request.put(`/opportunities/${id}/stage`, null, { params: { stage } })
export const deleteOpportunity = (id) => request.delete(`/opportunities/${id}`)

export const listClues = (params) => request.get('/clues', { params })
export const createClue = (data) => request.post('/clues', data)
export const updateClue = (id, data) => request.put(`/clues/${id}`, data)
export const deleteClue = (id) => request.delete(`/clues/${id}`)
export const convertClue = (id) => request.post(`/clues/${id}/convert`)
