import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
})

// JWT auto attach
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 401 → redirect login
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.clear()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

// ── AUTH ──
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login:    (data) => api.post('/auth/login', data),
}

// ── INVENTORY ──
export const inventoryAPI = {
  getAll:       ()         => api.get('/inventory'),
  add:          (data)     => api.post('/inventory', data),
  update:       (id, data) => api.put(`/inventory/${id}`, data),
  remove:       (id)       => api.delete(`/inventory/${id}`),
  getSummary:   ()         => api.get('/inventory/summary'),
  getHighRisk:  ()         => api.get('/inventory/high-risk'),
  getExpiring:  (days = 3) => api.get(`/inventory/expiring?days=${days}`),
  getCategories:()         => api.get('/inventory/categories'),
}

// ── RECIPES ──
export const recipeAPI = {
  getSuggestions: () => api.get('/recipes/suggestions'),
}

// ── PREDICTIONS ──
export const predictionAPI = {
  addRecord:       (data) => api.post('/predictions/records', data),
  getHistory:      ()     => api.get('/predictions/records'),
  predict:         (data) => api.post('/predictions/predict', data),
  getTrackedItems: ()     => api.get('/predictions/food-items'),
}

// ── WASTE ──
export const wasteAPI = {
  add:          (data) => api.post('/waste', data),
  getAll:       ()     => api.get('/waste'),
  getDashboard: ()     => api.get('/waste/dashboard'),
}

export default api