import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

export const taskApi = {
  getAll:   ()           => api.get('/tasks').then(r => r.data),
  getOne:   (id)         => api.get(`/tasks/${id}`).then(r => r.data),
  create:   (data)       => api.post('/tasks', data).then(r => r.data),
  update:   (id, data)   => api.put(`/tasks/${id}`, data).then(r => r.data),
  start:    (id)         => api.patch(`/tasks/${id}/start`).then(r => r.data),
  complete: (id)         => api.patch(`/tasks/${id}/complete`).then(r => r.data),
  delete:   (id)         => api.delete(`/tasks/${id}`),
}
