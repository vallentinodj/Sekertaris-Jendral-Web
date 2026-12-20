import {
  apiRequest,
  buildQueryString,
  PagedResponse,
  tokenStorage,
  UserProfile,
} from './apiClient';

export interface AuthTokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserProfile;
}

export const authApi = {
  async login(usernameOrEmail: string, password: string) {
    const data = await apiRequest<AuthTokenResponse>('/auth/login', {
      method: 'POST',
      skipAuth: true,
      body: JSON.stringify({ usernameOrEmail, password }),
    });
    tokenStorage.setSession(data.accessToken, data.refreshToken, data.user);
    return data;
  },
  async logout() {
    const refreshToken = tokenStorage.getRefreshToken();
    try {
      await apiRequest<void>('/auth/logout', {
        method: 'POST',
        body: JSON.stringify({ refreshToken }),
      });
    } finally {
      tokenStorage.clearSession();
    }
  },
  me: () => apiRequest<UserProfile>('/auth/me'),
};

export const cabinetPeriodsApi = {
  getAll: (params?: { search?: string; status?: string; isActive?: boolean; page?: number; size?: number }) =>
    apiRequest<PagedResponse<Record<string, unknown>>>(`/cabinet-periods${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/cabinet-periods/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/cabinet-periods', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/cabinet-periods/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
};

export const divisionsApi = {
  getAll: (params?: { cabinetPeriodId?: number; search?: string; active?: boolean; page?: number; size?: number }) =>
    apiRequest<PagedResponse<Record<string, unknown>>>(`/divisions${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/divisions/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/divisions', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/divisions/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
};

export const membersApi = {
  getAll: (params?: {
    cabinetPeriodId?: number;
    divisionId?: number;
    status?: string;
    search?: string;
    page?: number;
    size?: number;
  }) => apiRequest<PagedResponse<Record<string, unknown>>>(`/members${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/members/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/members', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/members/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  updateStatus: (id: number, status: string, reason?: string) =>
    apiRequest<Record<string, unknown>>(`/members/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status, reason }),
    }),
  getHistory: (id: number) => apiRequest<Record<string, unknown>[]>(`/members/${id}/history`),
};

export const workProgramsApi = {
  getAll: (params?: {
    cabinetPeriodId?: number;
    divisionId?: number;
    status?: string;
    search?: string;
    page?: number;
    size?: number;
  }) => apiRequest<PagedResponse<Record<string, unknown>>>(`/work-programs${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/work-programs/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/work-programs', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/work-programs/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  updateStatus: (id: number, status: string) =>
    apiRequest<Record<string, unknown>>(`/work-programs/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
  getMembers: (id: number) => apiRequest<Record<string, unknown>[]>(`/work-programs/${id}/members`),
  addMember: (id: number, payload: { memberId: number; taskRole: string; taskDescription?: string }) =>
    apiRequest<Record<string, unknown>>(`/work-programs/${id}/members`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateMember: (id: number, memberId: number, payload: { memberId: number; taskRole: string; taskDescription?: string }) =>
    apiRequest<Record<string, unknown>>(`/work-programs/${id}/members/${memberId}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  removeMember: (id: number, memberId: number) =>
    apiRequest<void>(`/work-programs/${id}/members/${memberId}`, { method: 'DELETE' }),
};

export const monitoringApi = {
  getIndicators: () => apiRequest<Record<string, unknown>[]>('/monitoring/indicators'),
  getAll: (params?: {
    cabinetPeriodId?: number;
    divisionId?: number;
    workProgramId?: number;
    category?: string;
    search?: string;
    page?: number;
    size?: number;
  }) => apiRequest<PagedResponse<Record<string, unknown>>>(`/monitoring${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/monitoring/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/monitoring', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/monitoring/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
};

export const memberAssessmentsApi = {
  getWeights: () => apiRequest<Record<string, number>>('/member-assessments/weights'),
  updateWeights: (payload: Record<string, number>) =>
    apiRequest<Record<string, number>>('/member-assessments/weights', {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  getAll: (params?: {
    cabinetPeriodId?: number;
    divisionId?: number;
    memberId?: number;
    quarter?: string;
    search?: string;
    page?: number;
    size?: number;
  }) => apiRequest<PagedResponse<Record<string, unknown>>>(`/member-assessments${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/member-assessments/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/member-assessments', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/member-assessments/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
};

export const divisionAssessmentsApi = {
  getWeights: () => apiRequest<Record<string, number>>('/division-assessments/weights'),
  updateWeights: (payload: Record<string, number>) =>
    apiRequest<Record<string, number>>('/division-assessments/weights', {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  getAll: (params?: {
    cabinetPeriodId?: number;
    divisionId?: number;
    quarter?: string;
    search?: string;
    page?: number;
    size?: number;
  }) => apiRequest<PagedResponse<Record<string, unknown>>>(`/division-assessments${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/division-assessments/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/division-assessments', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/division-assessments/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
};

export const awardsApi = {
  getAll: (params?: { cabinetPeriodId?: number; awardType?: string; quarter?: string; page?: number; size?: number }) =>
    apiRequest<PagedResponse<Record<string, unknown>>>(`/awards${buildQueryString(params)}`),
  getById: (id: number) => apiRequest<Record<string, unknown>>(`/awards/${id}`),
  create: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/awards', { method: 'POST', body: JSON.stringify(payload) }),
  getRanking: (params: { cabinetPeriodId: number; awardType: 'BEST_STAFF' | 'BEST_DIVISION'; quarter?: string }) =>
    apiRequest<Record<string, unknown>[]>(`/awards/ranking${buildQueryString(params)}`),
};

export const aspirationsApi = {
  getForms: (params?: { cabinetPeriodId?: number; status?: string; search?: string; page?: number; size?: number }) =>
    apiRequest<PagedResponse<Record<string, unknown>>>(`/aspiration-forms${buildQueryString(params)}`),
  createForm: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/aspiration-forms', { method: 'POST', body: JSON.stringify(payload) }),
  updateForm: (id: number, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/aspiration-forms/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  updateFormStatus: (id: number, status: 'OPEN' | 'CLOSED') =>
    apiRequest<Record<string, unknown>>(`/aspiration-forms/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
  getFormResponses: (id: number, params?: { page?: number; size?: number }) =>
    apiRequest<PagedResponse<Record<string, unknown>>>(`/aspiration-forms/${id}/responses${buildQueryString(params)}`),
  getAll: (params?: {
    cabinetPeriodId?: number;
    category?: string;
    status?: string;
    search?: string;
    page?: number;
    size?: number;
  }) => apiRequest<PagedResponse<Record<string, unknown>>>(`/aspirations${buildQueryString(params)}`),
  updateStatus: (id: number, status: string, internalNote?: string) =>
    apiRequest<Record<string, unknown>>(`/aspirations/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status, internalNote }),
    }),
};

export const publicAspirationsApi = {
  getForm: (token: string) =>
    apiRequest<Record<string, unknown>>(`/public/aspirations/forms/${encodeURIComponent(token)}`, {
      skipAuth: true,
    }),
  submit: (token: string, payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/public/aspirations/forms/${encodeURIComponent(token)}/submit`, {
      method: 'POST',
      skipAuth: true,
      body: JSON.stringify(payload),
    }),
};

export const accessPermissionsApi = {
  getAll: (params?: { cabinetPeriodId?: number; activeOnly?: boolean; page?: number; size?: number }) =>
    apiRequest<PagedResponse<Record<string, unknown>>>(`/access-permissions${buildQueryString(params)}`),
  grant: (payload: { cabinetPeriodId: number; granteeIdentifier: string; permissionLevel?: 'READ_ONLY' }) =>
    apiRequest<Record<string, unknown>>('/access-permissions', { method: 'POST', body: JSON.stringify(payload) }),
  revoke: (id: number) => apiRequest<void>(`/access-permissions/${id}`, { method: 'DELETE' }),
};

export const reportsApi = {
  getDashboard: (cabinetPeriodId?: number) =>
    apiRequest<Record<string, unknown>>(`/reports/dashboard${buildQueryString({ cabinetPeriodId })}`),
  getMonitoring: (cabinetPeriodId?: number) =>
    apiRequest<Record<string, unknown>>(`/reports/monitoring${buildQueryString({ cabinetPeriodId })}`),
  getMembers: (cabinetPeriodId?: number) =>
    apiRequest<Record<string, unknown>>(`/reports/members${buildQueryString({ cabinetPeriodId })}`),
  getDivisions: (cabinetPeriodId?: number) =>
    apiRequest<Record<string, unknown>>(`/reports/divisions${buildQueryString({ cabinetPeriodId })}`),
  getAspirations: (cabinetPeriodId?: number) =>
    apiRequest<Record<string, unknown>>(`/reports/aspirations${buildQueryString({ cabinetPeriodId })}`),
};
