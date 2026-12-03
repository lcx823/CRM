import request from './request'

export const reportDashboard = () => request.get('/report/dashboard')
export const reportOverview = () => request.get('/report/overview')
export const reportFunnel = () => request.get('/report/funnel')
export const reportIndustry = () => request.get('/report/industry')
export const reportPerformance = () => request.get('/report/performance')
export const reportTrend = () => request.get('/report/trend')
