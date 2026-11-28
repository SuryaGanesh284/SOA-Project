function resolveApiBaseUrl() {
  if (typeof window !== 'undefined') {
    // 1. Dynamic override from URL query parameter ?api=
    try {
      const params = new URLSearchParams(window.location.search)
      const queryApi = params.get('api')
      if (queryApi) {
        const clean = queryApi.endsWith('/api/v1') ? queryApi : `${queryApi.replace(/\/$/, '')}/api/v1`
        localStorage.setItem('archivalia-api-url', clean)
        return clean
      }
    } catch (_) {}

    // 2. Saved API URL in localStorage
    try {
      const saved = localStorage.getItem('archivalia-api-url')
      if (saved) return saved
    } catch (_) {}

    // 3. If deployed on HTTPS (e.g. Render https://archivalia-elibrary.onrender.com)
    if (window.location.protocol === 'https:' && !import.meta.env.VITE_API_URL) {
      return 'https://carol-transmission-interfaces-avoiding.trycloudflare.com/api/v1'
    }
  }

  const raw = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'
  return raw.endsWith('/api/v1') ? raw : `${raw.replace(/\/$/, '')}/api/v1`
}

const API_BASE_URL = resolveApiBaseUrl()
const TOKEN_KEY = 'archivalia-token'

export function getAuthToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setAuthToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
}

export async function apiRequest(endpoint, options = {}) {
  const url = `${API_BASE_URL}${endpoint}`
  const headers = {
    'Content-Type': 'application/json',
    'Bypass-Tunnel-Reminder': 'true',
    ...(options.headers || {}),
  }

  const token = getAuthToken()
  if (token && !headers.Authorization) {
    headers.Authorization = `Bearer ${token}`
  }

  const config = {
    ...options,
    headers,
  }

  try {
    const response = await fetch(url, config)
    const contentType = response.headers.get('content-type') || ''
    const isJson = contentType.includes('application/json')
    const data = isJson ? await response.json() : await response.text()

    if (!response.ok) {
      const errorMessage = data?.error || data?.message || `Request failed with status ${response.status}`
      return { error: errorMessage, status: response.status }
    }

    return { data, status: response.status }
  } catch (err) {
    return { error: 'Network error or backend is unavailable.', details: err.message }
  }
}

export const authApi = {
  login: async (email, password) => {
    return apiRequest('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    })
  },

  register: async (name, email, password, phone = '9876543210') => {
    return apiRequest('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, password, phone }),
    })
  },

  sendOtp: async (name, email, password, phone = '9876543210') => {
    return apiRequest('/auth/send-otp', {
      method: 'POST',
      body: JSON.stringify({ name, email, password, phone }),
    })
  },

  verifyOtp: async (email, otp) => {
    return apiRequest('/auth/verify-otp', {
      method: 'POST',
      body: JSON.stringify({ email, otp }),
    })
  },

  resendOtp: async (email) => {
    return apiRequest('/auth/resend-otp', {
      method: 'POST',
      body: JSON.stringify({ email }),
    })
  },

  getCurrentUser: async () => {
    return apiRequest('/users/me', {
      method: 'GET',
    })
  },

  updateProfile: async (name, email, phone) => {
    return apiRequest('/users/me', {
      method: 'PUT',
      body: JSON.stringify({ name, email, phone }),
    })
  },

  getAllUsers: async () => {
    return apiRequest('/users', {
      method: 'GET',
    })
  },
}

export const catalogApi = {
  getBooks: async (query, format) => {
    const params = new URLSearchParams()
    if (query) params.append('q', query)
    if (format) params.append('format', format)
    const qs = params.toString() ? `?${params.toString()}` : ''
    return apiRequest(`/books${qs}`, { method: 'GET' })
  },

  getBookById: async (id) => {
    return apiRequest(`/books/${id}`, { method: 'GET' })
  },

  getBookByTitle: async (title) => {
    return apiRequest(`/books/by-title/${encodeURIComponent(title)}`, { method: 'GET' })
  },

  upsertBook: async (draft) => {
    const payload = {
      originalTitle: draft.originalTitle || null,
      title: draft.title ? draft.title.trim() : '',
      author: draft.author ? draft.author.trim() : '',
      year: Number(draft.year),
      format: draft.format || 'ebooks',
      description: draft.description ? draft.description.trim() : '',
    }
    return apiRequest('/books', {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },

  getCopies: async () => {
    return apiRequest('/copies', { method: 'GET' })
  },

  updateCopyStatus: async (code, status) => {
    return apiRequest(`/copies/${code}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    })
  },
}

export const requirementsApi = {
  getRequirements: async () => {
    return apiRequest('/admin/inventory/requirements', { method: 'GET' })
  },

  addRequirement: async (draft) => {
    return apiRequest('/admin/inventory/requirements', {
      method: 'POST',
      body: JSON.stringify({
        title: draft.title ? draft.title.trim() : '',
        note: draft.note ? draft.note.trim() : '',
      }),
    })
  },

  fulfillRequirement: async (id) => {
    return apiRequest(`/admin/inventory/requirements/${id}/fulfill`, {
      method: 'PUT',
    })
  },
}

export const borrowApi = {
  getAllBorrows: async () => {
    return apiRequest('/borrows', { method: 'GET' })
  },

  getMyBorrows: async (userId) => {
    const qs = userId ? `?userId=${encodeURIComponent(userId)}` : ''
    return apiRequest(`/borrows/my${qs}`, { method: 'GET' })
  },

  borrowBook: async (title, copyCode, user = {}) => {
    return apiRequest('/borrows', {
      method: 'POST',
      body: JSON.stringify({
        title,
        copyCode: copyCode || null,
        userId: user.userId || 'USR-101',
        userName: user.name || 'Ben Bradle',
        userEmail: user.email || 'user@archivalia.test',
      }),
    })
  },

  returnBook: async (loanId) => {
    return apiRequest(`/borrows/${loanId}/return`, {
      method: 'POST',
    })
  },
}

export const fineApi = {
  createFine: async (fineData) => {
    return apiRequest('/fines', {
      method: 'POST',
      body: JSON.stringify({
        loanId: fineData.loanId || null,
        userId: fineData.userId || 'USR-101',
        userName: fineData.userName || 'Ben Bradle',
        userEmail: fineData.userEmail || 'user@archivalia.test',
        title: fineData.title,
        amount: Number(fineData.amount),
        reason: fineData.reason || 'Overdue return',
      }),
    })
  },

  getAllFines: async () => {
    return apiRequest('/fines', { method: 'GET' })
  },

  getMyFines: async (userId) => {
    const qs = userId ? `?userId=${encodeURIComponent(userId)}` : ''
    return apiRequest(`/fines/my${qs}`, { method: 'GET' })
  },

  payFine: async (fineId, paymentData = {}) => {
    return apiRequest(`/fines/${fineId}/pay`, {
      method: 'POST',
      body: JSON.stringify({
        reference: paymentData.reference || `pay_rzp_${Date.now()}`,
        method: paymentData.method || 'RAZORPAY_SANDBOX',
      }),
    })
  },

  waiveFine: async (fineId, reason = 'Administrative waiver') => {
    return apiRequest(`/fines/${fineId}/waive`, {
      method: 'POST',
      body: JSON.stringify({ reason }),
    })
  },

  createPaymentOrder: async (fineId) => {
    return apiRequest('/payments/create-order', {
      method: 'POST',
      body: JSON.stringify({ fineId }),
    })
  },

  verifyPayment: async (orderId, paymentId, fineId) => {
    return apiRequest('/payments/verify', {
      method: 'POST',
      body: JSON.stringify({ orderId, paymentId, fineId }),
    })
  },
}

export const dashboardApi = {
  getDashboardKpis: async () => {
    return apiRequest('/admin/dashboard', { method: 'GET' })
  },
}




