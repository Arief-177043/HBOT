import api from './api';
import type {
  AuthResponse, UserProfile, DashboardStats, Bed, Patient, Admission,
  Reservation, Analytics, Prediction, HospitalLayout, AllocationResult
} from '../types';

export const authApi = {
  login: (username: string, password: string) =>
    api.post<AuthResponse>('/auth/login', { username, password }),
  logout: () => api.post('/auth/logout'),
  getProfile: () => api.get<UserProfile>('/auth/profile'),
};

export const dashboardApi = {
  getStats: () => api.get<DashboardStats>('/dashboard/stats'),
  getAnalytics: () => api.get<Analytics>('/analytics'),
  getPredictions: () => api.get<Prediction>('/predictions'),
  getLayout: () => api.get<HospitalLayout>('/hospital/layout'),
  search: (q: string) => api.get('/search', { params: { q } }),
};

export const bedApi = {
  getAll: (params?: { status?: string; wardId?: string; equipment?: string }) =>
    api.get<Bed[]>('/beds', { params }),
  getById: (id: string) => api.get<Bed>(`/beds/${id}`),
  recommend: (patientId: string) => api.post<AllocationResult>(`/beds/recommend/${patientId}`),
};

export const patientApi = {
  getAll: () => api.get<Patient[]>('/patients'),
  getById: (id: string) => api.get<Patient>(`/patients/${id}`),
  create: (data: Partial<Patient>) => api.post<Patient>('/patients', data),
  update: (id: string, data: Partial<Patient>) => api.put<Patient>(`/patients/${id}`, data),
  smartAdmit: (id: string, doctorId?: string) =>
    api.post<Admission>(`/patients/${id}/admit`, null, { params: { doctorId } }),
};

export const admissionApi = {
  getActive: () => api.get<Admission[]>('/admissions'),
  discharge: (id: string) => api.post<Admission>(`/admissions/${id}/discharge`),
};

export const reservationApi = {
  getActive: () => api.get<Reservation[]>('/reservations'),
  create: (bedId: string, patientId: string, notes?: string) =>
    api.post<Reservation>('/reservations', null, { params: { bedId, patientId, notes } }),
  cancel: (id: string) => api.delete(`/reservations/${id}`),
};

export const cleaningApi = {
  getPending: () => api.get('/cleaning/pending'),
  getLogs: () => api.get('/cleaning/logs'),
  getAverageDuration: () => api.get<number>('/cleaning/average-duration'),
  start: (bedId: string) => api.post(`/cleaning/${bedId}/start`),
  disinfect: (bedId: string) => api.post(`/cleaning/${bedId}/disinfect`),
  inspect: (bedId: string) => api.post(`/cleaning/${bedId}/inspect`),
  complete: (bedId: string) => api.post(`/cleaning/${bedId}/complete`),
};

export const maintenanceApi = {
  getPending: () => api.get('/maintenance/pending'),
  getHistory: () => api.get('/maintenance/history'),
  start: (bedId: string, reason: string) =>
    api.post(`/maintenance/${bedId}/start`, null, { params: { reason } }),
  complete: (bedId: string, resolution: string) =>
    api.post(`/maintenance/${bedId}/complete`, null, { params: { resolution } }),
};

export const queueApi = {
  getWaiting: () => api.get<Patient[]>('/waiting-queue'),
};
