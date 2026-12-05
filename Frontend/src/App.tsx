import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'

type Project = { id: string; name: string; description: string | null; createdAt: string }
type Endpoint = { id: string; projectId: string; name: string; url: string; intervalSeconds: number; enabled: boolean }
type Check = { id: string; endpointId: string; statusCode: number | null; latencyMs: number; successful: boolean; errorMessage: string | null; checkedAt: string }

async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`/api${path}`, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(body?.detail ?? body?.message ?? `Request failed (${response.status})`)
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export default function App() {
  const [projects, setProjects] = useState<Project[]>([])
  const [projectId, setProjectId] = useState('')
  const [endpoints, setEndpoints] = useState<Endpoint[]>([])
  const [selectedEndpointId, setSelectedEndpointId] = useState('')
  const [checks, setChecks] = useState<Check[]>([])
  const [projectName, setProjectName] = useState('')
  const [projectDescription, setProjectDescription] = useState('')
  const [endpointName, setEndpointName] = useState('')
  const [endpointUrl, setEndpointUrl] = useState('')
  const [intervalSeconds, setIntervalSeconds] = useState(30)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const loadProjects = useCallback(async () => {
    try {
      const rows = await api<Project[]>('/projects')
      setProjects(rows)
      setProjectId(current => current && rows.some(row => row.id === current) ? current : rows[0]?.id ?? '')
      setError('')
    } catch (cause) { setError(cause instanceof Error ? cause.message : 'Could not load projects') }
  }, [])

  const loadEndpoints = useCallback(async () => {
    if (!projectId) { setEndpoints([]); setSelectedEndpointId(''); return }
    try {
      const rows = await api<Endpoint[]>(`/projects/${projectId}/endpoints`)
      setEndpoints(rows)
      setSelectedEndpointId(current => current && rows.some(row => row.id === current) ? current : rows[0]?.id ?? '')
    } catch (cause) { setError(cause instanceof Error ? cause.message : 'Could not load endpoints') }
  }, [projectId])

  const loadChecks = useCallback(async () => {
    if (!selectedEndpointId) { setChecks([]); return }
    try { setChecks(await api<Check[]>(`/endpoints/${selectedEndpointId}/checks?limit=20`)) }
    catch (cause) { setError(cause instanceof Error ? cause.message : 'Could not load check history') }
  }, [selectedEndpointId])

  useEffect(() => { void loadProjects() }, [loadProjects])
  useEffect(() => { void loadEndpoints() }, [loadEndpoints])
  useEffect(() => { void loadChecks() }, [loadChecks])
  useEffect(() => {
    const timer = window.setInterval(() => { void loadEndpoints(); void loadChecks() }, 15000)
    return () => window.clearInterval(timer)
  }, [loadEndpoints, loadChecks])

  async function submitProject(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError('')
    try {
      const created = await api<Project>('/projects', { method: 'POST', body: JSON.stringify({ name: projectName, description: projectDescription || null }) })
      setProjectName(''); setProjectDescription(''); await loadProjects(); setProjectId(created.id)
    } catch (cause) { setError(cause instanceof Error ? cause.message : 'Could not create project') }
    finally { setBusy(false) }
  }

  async function submitEndpoint(event: FormEvent) {
    event.preventDefault(); if (!projectId) return
    setBusy(true); setError('')
    try {
      const created = await api<Endpoint>(`/projects/${projectId}/endpoints`, { method: 'POST', body: JSON.stringify({ name: endpointName, url: endpointUrl, intervalSeconds }) })
      setEndpointName(''); setEndpointUrl(''); await loadEndpoints(); setSelectedEndpointId(created.id)
    } catch (cause) { setError(cause instanceof Error ? cause.message : 'Could not register endpoint') }
    finally { setBusy(false) }
  }

  return (
    <main className="shell">
      <header className="topbar">
        <div className="brand-mark" aria-hidden="true">S</div>
        <div><p className="eyebrow">SENTINEL AI</p><h1>API Monitor</h1></div>
        <span className="status-pill"><span />Monitoring active</span>
      </header>

      {error && <div className="error-banner" role="alert">{error}</div>}

      <section className="workspace">
        <div className="section-heading">
          <div><p className="eyebrow">MONITORING WORKSPACE</p><h2>Projects & endpoints</h2></div>
          <label className="project-picker">Project
            <select value={projectId} onChange={event => setProjectId(event.target.value)}>
              <option value="">Select project</option>
              {projects.map(project => <option key={project.id} value={project.id}>{project.name}</option>)}
            </select>
          </label>
        </div>

        <div className="panels">
          <section className="panel">
            <div className="panel-heading"><div><p className="eyebrow">GET STARTED</p><h3>New project</h3></div></div>
            <form onSubmit={submitProject} className="form-stack">
              <label>Project name<input required maxLength={120} value={projectName} onChange={event => setProjectName(event.target.value)} placeholder="Payments API" /></label>
              <label>Description <span className="optional">optional</span><textarea maxLength={1000} value={projectDescription} onChange={event => setProjectDescription(event.target.value)} placeholder="What does this service do?" rows={3} /></label>
              <button disabled={busy} type="submit">Create project</button>
            </form>
          </section>

          <section className="panel">
            <div className="panel-heading"><div><p className="eyebrow">PROJECT ENDPOINTS</p><h3>{projects.find(project => project.id === projectId)?.name ?? 'Choose a project'}</h3></div><span className="count-badge">{endpoints.length} monitored</span></div>
            {projectId ? <form onSubmit={submitEndpoint} className="endpoint-form">
              <label>Endpoint name<input required maxLength={120} value={endpointName} onChange={event => setEndpointName(event.target.value)} placeholder="Production health" /></label>
              <label>HTTP URL<input required type="url" value={endpointUrl} onChange={event => setEndpointUrl(event.target.value)} placeholder="https://api.example.com/health" /></label>
              <div className="inline-fields"><label>Interval (seconds)<input type="number" min={10} max={86400} value={intervalSeconds} onChange={event => setIntervalSeconds(Number(event.target.value))} /></label><button disabled={busy} type="submit">Add endpoint</button></div>
            </form> : <p className="empty">Create or select a project to register an endpoint.</p>}
            <div className="endpoint-list">
              {endpoints.map(endpoint => <button key={endpoint.id} className={`endpoint-row ${selectedEndpointId === endpoint.id ? 'selected' : ''}`} onClick={() => setSelectedEndpointId(endpoint.id)} type="button">
                <span className="endpoint-dot" /><span className="endpoint-details"><strong>{endpoint.name}</strong><small>{endpoint.url}</small></span><span className="interval">{endpoint.intervalSeconds}s</span>
              </button>)}
              {projectId && endpoints.length === 0 && <p className="empty">No endpoints registered yet.</p>}
            </div>
          </section>
        </div>

        <section className="panel history-panel">
          <div className="panel-heading"><div><p className="eyebrow">LATEST RESULTS</p><h3>Monitoring history</h3></div><button className="refresh" type="button" onClick={() => { void loadEndpoints(); void loadChecks() }}>Refresh</button></div>
          {!selectedEndpointId ? <p className="empty">Register an endpoint to see its check history.</p> : checks.length === 0 ? <p className="empty">Waiting for the first scheduled check…</p> : <div className="table-wrap"><table>
            <thead><tr><th>Result</th><th>Status</th><th>Latency</th><th>Checked at</th><th>Details</th></tr></thead>
            <tbody>{checks.map(check => <tr key={check.id}><td><span className={`result ${check.successful ? 'ok' : 'failed'}`}>{check.successful ? 'Healthy' : 'Failed'}</span></td><td>{check.statusCode ?? '—'}</td><td>{check.latencyMs} ms</td><td>{new Date(check.checkedAt).toLocaleString()}</td><td>{check.errorMessage ?? '—'}</td></tr>)}</tbody>
          </table></div>}
        </section>
      </section>
      <footer>Checks run on a schedule and results refresh every 15 seconds.</footer>
    </main>
  )
}
