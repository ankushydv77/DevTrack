export default function TopBar({ user, active, setActive, onLogout }) {
  return <header className="topbar">
    <div className="topbrand"><span>DT</span><div><strong>DevTrack</strong><small>Issue & Project Management</small></div></div>
    <nav>
      {['dashboard','issues','projects'].map(tab =>
        <button key={tab} className={active===tab?'active':''} onClick={() => setActive(tab)}>{tab}</button>)}
    </nav>
    <div className="user-box">
      <div><strong>{user.name}</strong><small>{user.role}</small></div>
      <button className="ghost" onClick={onLogout}>Logout</button>
    </div>
  </header>
}
