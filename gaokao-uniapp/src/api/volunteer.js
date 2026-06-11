import { get, post } from './request.js'
export const recommend = (data) => post('/volunteer/recommend', data)
export const savePlan = (data) => post('/volunteer/plan', data)
export const getPlans = (userId) => get('/volunteer/plans', { userId })
