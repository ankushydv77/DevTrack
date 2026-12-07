import { useEffect, useState } from 'react'
import { api } from '../api'

const STATUSES = ['OPEN','IN_PROGRESS','RESOLVED','CLOSED']
const PRIORITIES = ['LOW','MEDIUM','HIGH','CRITICAL']

export default function Issues({ user, onChanged }) {
  const [issues, setIssues] = useState([])
  const [pageData, setPageData] = useState({number:0,totalPages:1,totalElements:0})
  const [projects, setProjects] = useState([])
  const [developers, setDevelopers] = useState([])
  const [filters, setFilters] = useState({status:'',priority:'',projectId:'',q:''})
  const [form, setForm] = useState({title:'',description:'',priority:'MEDIUM',projectId:'',assigneeId:''})
  const [error, setError] = useState('')

  useEffect(() => {
    api('/projects').then(p => { setProjects(p); if (p[0]) setForm(f => ({...f,projectId:String(p[0].id)})) })
    if (user.role === 'ADMIN') api('/users/developers').then(setDevelopers).catch(()=>{})
  }, [user.role])

  const load = async (page=0) => {
    setError('')
    const params = new URLSearchParams({page:String(page),size:'10'})
    Object.entries(filters).forEach(([k,v]) => { if(v) params.set(k,v) })
    try {
      const d = await api(`/issues?${params}`)
      setIssues(d.content || []); setPageData(d)
    } catch(e) { setError(e.message) }
  }
  useEffect(() => { load(0) }, [filters.status, filters.priority, filters.projectId])

  const create = async e => {
    e.preventDefault(); setError('')
    const payload = {...form, projectId:Number(form.projectId), assigneeId: form.assigneeId ? Number(form.assigneeId) : null}
    try {
      await api('/issues',{method:'POST',body:JSON.stringify(payload)})
      setForm(f=>({...f,title:'',description:'',assigneeId:''})); await load(0); onChanged()
    } catch(e) { setError(e.message) }
  }

  const assign = async (id, assigneeId) => {
    if (!assigneeId) return
    try { await api(`/issues/${id}/assign`,{method:'PUT',body:JSON.stringify({assigneeId:Number(assigneeId)})}); await load(pageData.number); onChanged() }
    catch(e) { setError(e.message) }
  }

  const status = async (id, next) => {
    try { await api(`/issues/${id}/status`,{method:'PUT',body:JSON.stringify({status:next})}); await load(pageData.number); onChanged() }
    catch(e) { setError(e.message) }
  }

  const remove = async id => {
    if (!confirm('Delete issue?')) return
    try { await api(`/issues/${id}`,{method:'DELETE'}); await load(pageData.number); onChanged() }
    catch(e) { setError(e.message) }
  }

  const canStatus = issue => user.role === 'ADMIN' || (user.role === 'DEVELOPER' && issue.assignee?.id === user.userId)

  return <div>
    <div className="section-heading"><div><p className="eyebrow">DELIVERY WORK</p><h2>Issues</h2></div><p>Report, prioritize, assign, filter and move work through its lifecycle.</p></div>
    {error && <div className="error-box">{error}</div>}

    <form className="panel issue-form" onSubmit={create}>
      <h3>Report an issue</h3>
      <div className="form-grid">
        <label>Title<input value={form.title} onChange={e=>setForm({...form,title:e.target.value})} required /></label>
        <label>Project<select value={form.projectId} onChange={e=>setForm({...form,projectId:e.target.value})} required>
          <option value="">Select project</option>{projects.map(p=><option key={p.id} value={p.id}>{p.name}</option>)}</select></label>
        <label>Priority<select value={form.priority} onChange={e=>setForm({...form,priority:e.target.value})}>{PRIORITIES.map(p=><option key={p}>{p}</option>)}</select></label>
        {user.role==='ADMIN' && <label>Assign now<select value={form.assigneeId} onChange={e=>setForm({...form,assigneeId:e.target.value})}>
          <option value="">Unassigned</option>{developers.map(d=><option key={d.id} value={d.id}>{d.name}</option>)}</select></label>}
      </div>
      <label>Description<textarea value={form.description} onChange={e=>setForm({...form,description:e.target.value})} required /></label>
      <button className="primary">Create issue</button>
    </form>

    <div className="panel filters">
      <input placeholder="Search title/description" value={filters.q} onChange={e=>setFilters({...filters,q:e.target.value})} onKeyDown={e=>{if(e.key==='Enter'){e.preventDefault();load(0)}}}/>
      <select value={filters.status} onChange={e=>setFilters({...filters,status:e.target.value})}><option value="">All statuses</option>{STATUSES.map(s=><option key={s}>{s}</option>)}</select>
      <select value={filters.priority} onChange={e=>setFilters({...filters,priority:e.target.value})}><option value="">All priorities</option>{PRIORITIES.map(p=><option key={p}>{p}</option>)}</select>
      <select value={filters.projectId} onChange={e=>setFilters({...filters,projectId:e.target.value})}><option value="">All projects</option>{projects.map(p=><option key={p.id} value={p.id}>{p.name}</option>)}</select>
      <button className="secondary" onClick={()=>load(0)} type="button">Search</button>
    </div>

    <div className="issue-list">{issues.map(i => <article className="issue-card" key={i.id}>
      <div className="issue-main">
        <div className="badges"><span className={`badge priority-${i.priority.toLowerCase()}`}>{i.priority}</span><span className="badge">{i.status}</span><span className="badge subtle">#{i.id}</span></div>
        <h3>{i.title}</h3><p>{i.description}</p>
        <small>{i.project.name} · Reporter: {i.reporter.name} · Assignee: {i.assignee?.name || 'Unassigned'}</small>
      </div>
      <div className="issue-actions">
        {user.role==='ADMIN' && <select value={i.assignee?.id || ''} onChange={e=>assign(i.id,e.target.value)}><option value="">Assign developer</option>{developers.map(d=><option key={d.id} value={d.id}>{d.name}</option>)}</select>}
        {canStatus(i) && <select value={i.status} onChange={e=>status(i.id,e.target.value)}>{STATUSES.map(s=><option key={s}>{s}</option>)}</select>}
        {user.role==='ADMIN' && <button className="danger-link" onClick={()=>remove(i.id)}>Delete</button>}
      </div>
    </article>)}</div>

    <div className="pagination"><button disabled={pageData.number<=0} onClick={()=>load(pageData.number-1)}>Previous</button><span>Page {pageData.number+1} / {Math.max(pageData.totalPages,1)} · {pageData.totalElements} issues</span><button disabled={pageData.number+1>=pageData.totalPages} onClick={()=>load(pageData.number+1)}>Next</button></div>
  </div>
}
