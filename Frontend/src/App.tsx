export default function App() {
  return (
    <main className="shell">
      <header className="topbar">
        <div className="brand-mark" aria-hidden="true">I</div>
        <div>
          <p className="eyebrow">INCIDENT INTELLIGENCE</p>
          <h1>IncidentLens</h1>
        </div>
        <span className="status-pill"><span />Foundation setup</span>
      </header>

      <section className="welcome-card">
        <p className="eyebrow">DAY 1 · PROJECT FOUNDATION</p>
        <h2>Investigate what broke, with evidence.</h2>
        <p className="intro">IncidentLens will help small engineering teams turn application logs into clear incident investigations and actionable reports.</p>
        <div className="foundation-list">
          <div><span>01</span><p><strong>Ingest and normalize logs</strong><small>HTTP batches and file uploads</small></p></div>
          <div><span>02</span><p><strong>Group errors into incidents</strong><small>Deterministic rules, backed by stored logs</small></p></div>
          <div><span>03</span><p><strong>Investigate with evidence</strong><small>A read-only AI agent in a later milestone</small></p></div>
        </div>
        <p className="scope-note">This setup milestone establishes the app foundations. Product features will be added one milestone at a time.</p>
      </section>

      <footer>Spring Boot · React + TypeScript · Python · Neon PostgreSQL</footer>
    </main>
  )
}
