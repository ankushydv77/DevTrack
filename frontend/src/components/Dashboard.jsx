import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Dashboard({ refreshKey }) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => {
    api('/dashboard').then(setData).catch(e => setError(e.message))
  }, [refreshKey])
  if (error) return <div className="error-box">{error}</div>
  if (!data) return <p>Loading dashboard…</p>
  const cards = [
    ['Projects', data.totalProjects], ['All Issues', data.totalIssues], ['Open', data.openIssues],
    ['In Progress', data.inProgressIssues], ['Resolved', data.resolvedIssues], ['Closed', data.closedIssues],
    ['Assigned to Me', data.myAssignedIssues]
  ]
  return <div>
    <div className="section-heading"><div><p className="eyebrow">OVERVIEW</p><h2>Dashboard</h2></div><p>Live counts from the Spring Boot API.</p></div>
    <div className="stats-grid">{cards.map(([label,value]) => <article className="stat" key={label}><span>{label}</span><strong>{value}</strong></article>)}</div>
    <article className="panel workflow-panel">
      <h3>How DevTrack flows</h3>
      <div className="flow"><span>React UI</span><b>→</b><span>JWT Request</span><b>→</b><span>Controller</span><b>→</b><span>Service</span><b>→</b><span>Repository/JPA</span><b>→</b><span>MySQL</span></div>
      <p>The service layer holds role checks and status-transition rules so the API stays consistent even if another frontend is added later.</p>
    </article>
  </div>
}
