import { useState } from 'react'
import { login, register } from '../api'

const DEMOS = [
  ['Admin', 'admin@devtrack.local'],
  ['Developer', 'developer@devtrack.local'],
  ['Tester', 'tester@devtrack.local']
]

export default function AuthScreen({ onAuthenticated }) {
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'TESTER' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const data = mode === 'login'
        ? await login(form.email, form.password)
        : await register(form)
      onAuthenticated(data)
    } catch (e) { setError(e.message) }
    finally { setLoading(false) }
  }

  const useDemo = ([, email]) => {
    setMode('login')
    setForm(f => ({ ...f, email }))
  }

  return <div className="auth-page">
    <section className="auth-hero">
      <div className="brand-mark">DT</div>
      <p className="eyebrow">ISSUE & PROJECT MANAGEMENT</p>
      <h1>Track work. Fix issues. Ship with clarity.</h1>
      <p>DevTrack demonstrates a Java Spring Boot + React workflow with JWT security, RBAC, JPA/MySQL, validation, filtering and testable business rules.</p>
      <div className="demo-grid">
        {DEMOS.map(d => <button key={d[0]} className="demo-card" onClick={() => useDemo(d)}>
          <strong>{d[0]}</strong><span>{d[1]}</span><small>Enter the configured demo password</small>
        </button>)}
      </div>
    </section>

    <section className="auth-card">
      <div className="tabs">
        <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
        <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
      </div>
      <form onSubmit={submit}>
        {mode === 'register' && <label>Name<input value={form.name} onChange={e => setForm({...form, name:e.target.value})} required minLength="2" /></label>}
        <label>Email<input type="email" value={form.email} onChange={e => setForm({...form, email:e.target.value})} required /></label>
        <label>Password<input type="password" value={form.password} onChange={e => setForm({...form, password:e.target.value})} required minLength="8" /></label>
        {mode === 'register' && <label>Role<select value={form.role} onChange={e => setForm({...form, role:e.target.value})}>
          <option value="TESTER">Tester</option>
          <option value="DEVELOPER">Developer</option>
        </select></label>}
        {error && <div className="error-box">{error}</div>}
        <button className="primary" disabled={loading}>{loading ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create account'}</button>
      </form>
      {mode === 'register' && <p className="hint">ADMIN cannot be created through public registration. The seeded admin account is used for project creation and assignment.</p>}
    </section>
  </div>
}
