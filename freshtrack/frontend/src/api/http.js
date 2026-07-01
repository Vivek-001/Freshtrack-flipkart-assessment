const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

export class ApiError extends Error {
  constructor(message, status, details) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.details = details
  }
}

function getToken() {
  return localStorage.getItem('freshtrack.token')
}

function buildQuery(params = {}) {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query.append(key, value)
    }
  })
  const text = query.toString()
  return text ? `?${text}` : ''
}

async function request(path, options = {}) {
  const headers = new Headers(options.headers || {})
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)
  if (options.body && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
  }
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers
  })

  if (!response.ok) {
    let payload = null
    try {
      payload = await response.json()
    } catch (_) {
      payload = null
    }
    const message = payload?.message || `Request failed with status ${response.status}`
    throw new ApiError(message, response.status, payload)
  }

  if (response.status === 204) return null
  const contentType = response.headers.get('content-type') || ''
  if (contentType.includes('application/json')) return response.json()
  return response.blob()
}

export const api = {
  login: (usernameOrEmail, password) => request('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ usernameOrEmail, password })
  }),
  me: () => request('/auth/me'),
  myWarehouses: () => request('/warehouses/my'),
  adminWarehouses: () => request('/admin/warehouses'),
  createWarehouse: (payload) => request('/admin/warehouses', { method: 'POST', body: JSON.stringify(payload) }),
  listUsers: () => request('/admin/users'),
  createUser: (payload) => request('/admin/users', { method: 'POST', body: JSON.stringify(payload) }),
  assignWarehouses: (userId, warehouseIds) => request(`/admin/users/${userId}/warehouse-mappings`, {
    method: 'POST',
    body: JSON.stringify({ warehouseIds })
  }),
  uploadInvoice: (file) => {
    const form = new FormData()
    form.append('file', file)
    return request('/admin/invoices/upload', { method: 'POST', body: form })
  },
  hubInvoices: (warehouseId) => request(`/hub/invoices${buildQuery({ warehouseId })}`),
  invoiceLines: (warehouseId, invoiceId) => request(`/hub/invoices/${encodeURIComponent(invoiceId)}${buildQuery({ warehouseId })}`),
  scan: (payload) => request('/hub/receive/scan', { method: 'POST', body: JSON.stringify(payload) }),
  adjust: (payload) => request('/hub/receive/adjust', { method: 'POST', body: JSON.stringify(payload) }),
  override: (payload) => request('/hub/receive/override', { method: 'POST', body: JSON.stringify(payload) }),
  reconciliation: (params) => request(`/admin/reports/reconciliation${buildQuery(params)}`),
  exportReconciliation: async (params) => {
    const query = buildQuery(params)
    return request(`/admin/reports/reconciliation/export${query}`)
  }
}

export { API_BASE_URL }
