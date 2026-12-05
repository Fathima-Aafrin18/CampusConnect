import axios from 'axios';

const api = axios.create({ baseURL: (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, ''), headers: { 'Content-Type': 'application/json' } });
export function setAccessToken(token) {
  if (token) api.defaults.headers.common.Authorization = `Bearer ${token}`;
  else delete api.defaults.headers.common.Authorization;
}
export function messageFromError(error) {
  if (!error.response) return 'Could not connect to the server. Check that the backend is running.';
  const data = error.response.data;
  if (data?.details && Object.keys(data.details).length) return Object.values(data.details).join('. ');
  return data?.message || ({ 400: 'Please check the information and try again.', 404: 'The requested student could not be found.', 409: 'A student with these details already exists.', 500: 'The server encountered an error. Please try again.' }[error.response.status] || 'Something went wrong. Please try again.');
}
export const studentApi = {
  list: () => api.get('/api/students').then(r => r.data),
  get: id => api.get(`/api/students/${id}`).then(r => r.data),
  search: keyword => api.get('/api/students/search', { params: { keyword } }).then(r => r.data),
  create: data => api.post('/api/students', data).then(r => r.data),
  update: (id, data) => api.put(`/api/students/${id}`, data).then(r => r.data),
  remove: id => api.delete(`/api/students/${id}`).then(r => r.data),
};

export const authApi = {
  register: data => api.post('/api/auth/register', data).then(r => r.data),
  login: data => api.post('/api/auth/login', data).then(r => r.data),
  logout: () => api.post('/api/auth/logout').then(r => r.data),
  me: () => api.get('/api/auth/me').then(r => r.data),
};

export const profileApi = {
  get: () => api.get('/api/profile').then(r => r.data),
  update: data => api.put('/api/profile', data).then(r => r.data),
};

const multipart = (data, fileKey, file) => {
  const form = new FormData();
  form.append(fileKey === 'photo' ? 'item' : 'claim', new Blob([JSON.stringify(data)], { type: 'application/json' }));
  if (file) form.append(fileKey, file);
  return form;
};

export const itemApi = type => ({
  list: params => api.get(`/api/${type}`, { params }).then(r => r.data),
  mine: params => api.get(`/api/${type}/my`, { params }).then(r => r.data),
  get: id => api.get(`/api/${type}/${id}`).then(r => r.data),
  create: (data, photo) => api.post(`/api/${type}`, multipart(data, 'photo', photo), { headers: { 'Content-Type': 'multipart/form-data' } }).then(r => r.data),
  update: (id, data, photo) => api.put(`/api/${type}/${id}`, multipart(data, 'photo', photo), { headers: { 'Content-Type': 'multipart/form-data' } }).then(r => r.data),
  cancel: id => api.delete(`/api/${type}/${id}`),
  photoUrl: id => `${api.defaults.baseURL}/api/${type}/${id}/photo`,
});

export const claimApi = {
  create: (foundId, data, proof) => api.post(`/api/found-items/${foundId}/claims`, multipart(data, 'proof', proof), { headers: { 'Content-Type': 'multipart/form-data' } }).then(r => r.data),
  mine: () => api.get('/api/claims/my').then(r => r.data),
  admin: () => api.get('/api/admin/claims').then(r => r.data),
  review: (id, decision, remarks) => api.post(`/api/admin/claims/${id}/${decision}`, { remarks }).then(r => r.data),
  proof: id => api.get(`/api/claims/${id}/proof`, { responseType: 'blob' }).then(r => r.data),
  proofUrl: id => `${api.defaults.baseURL}/api/claims/${id}/proof`,
};

export const matchesApi = {
  mine: () => api.get('/api/matches/my').then(r => r.data),
  admin: () => api.get('/api/admin/matches').then(r => r.data),
};

export const dashboardApi = {
  student: () => api.get('/api/dashboard/student').then(r => r.data),
  admin: () => api.get('/api/dashboard/admin').then(r => r.data),
};

export const notificationsApi = {
  mine: () => api.get('/api/notifications').then(r => r.data),
  read: id => api.put(`/api/notifications/${id}/read`).then(r => r.data),
};

export const adminApi = {
  users: () => api.get('/api/admin/users').then(r => r.data),
  setUserStatus: (id, status) => api.put(`/api/admin/users/${id}/status`, { status }).then(r => r.data),
  recoveries: () => api.get('/api/admin/recoveries').then(r => r.data),
  completeRecovery: (id, remarks) => api.post(`/api/admin/recoveries/${id}/complete`, { remarks }).then(r => r.data),
  auditLogs: () => api.get('/api/admin/audit-logs').then(r => r.data),
};
