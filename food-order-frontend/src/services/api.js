import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests if available
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Auth API
export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  forgotPassword: (data) => api.post('/auth/forgot-password', data),
  resetPassword: (data) => api.post('/auth/reset-password', data),
};

// Menu Items API
export const menuAPI = {
  getAll: () => api.get('/menu-items'),
  getAvailable: () => api.get('/menu-items/available'),
  getById: (id) => api.get(`/menu-items/${id}`),
  getByCategory: (categoryId) => api.get(`/menu-items/category/${categoryId}`),
  getAvailableByCategory: (categoryId) => api.get(`/menu-items/category/${categoryId}/available`),
  create: (data) => api.post('/menu-items', data),
  update: (id, data) => api.put(`/menu-items/${id}`, data),
  delete: (id) => api.delete(`/menu-items/${id}`),
  toggleAvailability: (id) => api.patch(`/menu-items/${id}/availability`),
};

// Categories API
export const categoryAPI = {
  getAll: () => api.get('/categories'),
  getActive: () => api.get('/categories/active'),
  getById: (id) => api.get(`/categories/${id}`),
  create: (data) => api.post('/categories', data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  delete: (id) => api.delete(`/categories/${id}`),
};

// Orders API
export const orderAPI = {
  create: (data) => api.post('/orders', data),
  getById: (id) => api.get(`/orders/${id}`),
  getByNumber: (orderNumber) => api.get(`/orders/number/${orderNumber}`),
  getAll: () => api.get('/orders'),
  getByCustomer: (customerId) => api.get(`/orders/customer/${customerId}`),
  getByStatus: (status) => api.get(`/orders/status/${status}`),
  updateStatus: (id, status) => api.put(`/orders/${id}/status`, null, { params: { status } }),
  addItem: (id, data) => api.post(`/orders/${id}/items`, data),
  removeItem: (orderId, orderItemId) => api.delete(`/orders/${orderId}/items/${orderItemId}`),
  delete: (id) => api.delete(`/orders/${id}`),
};

// Customers API
export const customerAPI = {
  getAll: () => api.get('/customers'),
  getById: (id) => api.get(`/customers/${id}`),
  getByEmail: (email) => api.get(`/customers/email/${email}`),
  create: (data) => api.post('/customers', data),
  update: (id, data) => api.put(`/customers/${id}`, data),
  delete: (id) => api.delete(`/customers/${id}`),
  addLoyaltyPoints: (id, points) => api.post(`/customers/${id}/loyalty-points`, null, { params: { points } }),
};

// Reservations API
export const reservationAPI = {
  create: (data) => api.post('/reservations', data),
  getById: (id) => api.get(`/reservations/${id}`),
  getAll: () => api.get('/reservations'),
  getByCustomer: (customerId) => api.get(`/reservations/customer/${customerId}`),
  getByTable: (tableId) => api.get(`/reservations/table/${tableId}`),
  getUpcomingByCustomer: (customerId) => api.get(`/reservations/customer/${customerId}/upcoming`),
  update: (id, data) => api.put(`/reservations/${id}`, data),
  cancel: (id) => api.post(`/reservations/${id}/cancel`),
  delete: (id) => api.delete(`/reservations/${id}`),
};

// Tables API
export const tableAPI = {
  getAll: () => api.get('/tables'),
  getAvailable: () => api.get('/tables/available'),
  getById: (id) => api.get(`/tables/${id}`),
  getByNumber: (tableNumber) => api.get(`/tables/number/${tableNumber}`),
  getByCapacity: (minCapacity) => api.get(`/tables/capacity/${minCapacity}`),
  create: (data) => api.post('/tables', data),
  update: (id, data) => api.put(`/tables/${id}`, data),
  delete: (id) => api.delete(`/tables/${id}`),
  toggleAvailability: (id) => api.patch(`/tables/${id}/availability`),
};

// Payments API
export const paymentAPI = {
  create: (data) => api.post('/payments', data),
  getById: (id) => api.get(`/payments/${id}`),
  getByOrder: (orderId) => api.get(`/payments/order/${orderId}`),
  process: (id) => api.post(`/payments/${id}/process`),
  refund: (id) => api.post(`/payments/${id}/refund`),
};

export default api;
