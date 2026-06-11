import { get } from './request.js'
export const byScore = (p) => get('/admission/byScore', p)
export const bySchool = (p) => get('/admission/bySchool', p)
