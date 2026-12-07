import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Projects({ user, onChanged }) {
  const [projects, setProjects] = useState([])
  const [form, setForm] = useState({ name:'', description:'' })
  const [error, setError] = useState('')

  const load = () => api('/projects').then(setProjects).catch(e => setError(e.message))
  useEffect(load, [])

  const create = async e => {
    e.preventDefault(); setError('')
    try {
      await api('/projects', { method:'POST', body:JSON.stringify(form) })
      setForm({name:'',description:''}); await load(); onChanged()
    } catch(e) { setError(e.message) }
  }

  const remove = async id => {
    if (!confirm('Delete this project? Delete its issues first if the database rejects the operation.')) return
    try { await api(`/projects/${id}`, {method:'DELETE'}); await load(); onChanged() }
    catch(e) { setError(e.message) }
  }

  return <div>
    <div className="section-heading"><div><p className="eyebrow">PROJECT SPACE</p><h2>Projects</h2></div><p>ADMIN manages project records; all authenticated roles can view them.</p></div>
    {error && <div className="error-box">{error}</div>}
    {user.role === 'ADMIN' && <form className="panel inline-form" onSubmit={create}>
      <h3>Create project</h3>
      <input placeholder="Project name" value={form.name} onChange={e=>setForm({...form,name:e.target.value})} required />
      <textarea placeholder="Description" value={form.description} onChange={e=>setForm({...form,description:e.target.value})} required />
      <button className="primary">Create project</button>
    </form>}
    <div className="project-grid">{projects.map(p => <article className="project-card" key={p.id}>
      <div className="card-head"><span>#{p.id}</span>{user.role==='ADMIN' && <button className="danger-link" onClick={()=>remove(p.id)}>Delete</button>}</div>
      <h3>{p.name}</h3><p>{p.description}</p>
      <small>Owner: {p.owner?.name} · Updated {new Date(p.updatedAt).toLocaleString()}</small>
    </article>)}</div>
  </div>
}
