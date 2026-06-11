import { get } from './request.js'
export const list = (p) => get('/university/list', p)
export const search = (p) => get('/university/search', p)
export const detail = (schoolId) => get(`/university/${schoolId}`)
