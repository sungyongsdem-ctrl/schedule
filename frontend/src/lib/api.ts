import axios from 'axios'

const BASE_URL = process.env.NEXT_PUBLIC_API_URL || '/api'

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  if (typeof window !== 'undefined') {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (res) => res,
  (err) => Promise.reject(err)
)

export default api

export const authApi = {
  register: (data: { name: string; phone: string; password: string; email?: string }) =>
    api.post('/auth/register', data),
  login: (data: { phone: string; password: string }) =>
    api.post('/auth/login', data),
  changePassword: (data: { currentPassword: string; newPassword: string }) =>
    api.put('/auth/password', data),
  getProfile: () => api.get('/auth/me'),
  updateProfile: (data: unknown) => api.put('/auth/me', data),
}

export const scheduleApi = {
  getAll: (params?: { startDate?: string; endDate?: string }) =>
    api.get('/schedules', { params }),
  getById: (id: number) => api.get(`/schedules/${id}`),
  create: (data: unknown) => api.post('/schedules', data),
  update: (id: number, data: unknown) => api.put(`/schedules/${id}`, data),
  delete: (id: number) => api.delete(`/schedules/${id}`),
  invite: (id: number, userIds: number[]) =>
    api.post(`/schedules/${id}/invite`, { userIds }),
  updateProgress: (id: number, progress: number) =>
    api.put(`/schedules/${id}/progress`, { progress }),
}

export const chatApi = {
  getRooms: () => api.get('/chat/rooms'),
  getMessages: (roomId: number, page = 0) =>
    api.get(`/chat/rooms/${roomId}/messages`, { params: { page, size: 50 } }),
  uploadFile: (roomId: number, file: File) => {
    const form = new FormData()
    form.append('file', file)
    return api.post(`/chat/rooms/${roomId}/files`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
}

export const friendApi = {
  getAll: () => api.get('/friends'),
  add: (data: { phone: string; name: string }) => api.post('/friends', data),
  remove: (friendId: number) => api.delete(`/friends/${friendId}`),
  search: (phone: string) => api.get('/friends/search', { params: { phone } }),
}

export const paymentApi = {
  get: () => api.get('/payment'),
  save: (data: unknown) => api.post('/payment', data),
  update: (data: unknown) => api.put('/payment', data),
}
