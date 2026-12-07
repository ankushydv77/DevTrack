const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

export async function api(path, options = {}) {
  const token = localStorage.getItem('devtrack_token')
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  if (token) headers.Authorization = `Bearer ${token}`

  const response = await fetch(`${API_URL}${path}`, { ...options, headers })
  if (response.status === 204) return null

  let data = null
  const text = await response.text()
  if (text) {
    try { data = JSON.parse(text) } catch { data = { message: text } }
  }

  if (!response.ok) {
    if (response.status === 401 && token) {
      localStorage.removeItem('devtrack_token')
      localStorage.removeItem('devtrack_user')
    }
    const validation = data?.validationErrors
      ? Object.values(data.validationErrors).join(', ')
      : ''
    throw new Error(validation || data?.message || `Request failed: ${response.status}`)
  }
  return data
}

export async function login(email, password) {
  return api('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password })
  })
}

export async function register(payload) {
  return api('/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}
