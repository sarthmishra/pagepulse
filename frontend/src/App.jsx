import { useState } from 'react'

// CONSTANT: API_BASE - the backend's base URL. Kept as one constant so deploying to a real
// host only means changing this one line (or wiring it to an env var later).
const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080'

// COMPONENT: App - the single top-level component for this simple tool.
// Everything (form state, request state, result state) lives here via useState hooks
// since the app is small enough not to need separate child components or a state library.
function App() {
  // STATE VARIABLES:
  // url          - the text currently typed into the input field (controlled input)
  // report       - the successful JSON response from the backend, or null if none yet
  // error        - a human-readable error message, or null if there's no error
  // isLoading    - true while a request is in flight, used to disable the button and show a spinner
  const [url, setUrl] = useState('')
  const [report, setReport] = useState(null)
  const [error, setError] = useState(null)
  const [isLoading, setIsLoading] = useState(false)

  // FUNCTION: handleSubmit - runs when the form is submitted (button click or Enter key).
  // async/await is used because fetch() returns a Promise.
  async function handleSubmit(e) {
    e.preventDefault() // stop the browser's default full-page-reload form submission

    // Reset previous results before starting a new request, so stale data never lingers on screen.
    setReport(null)
    setError(null)
    setIsLoading(true)

    try {
      const response = await fetch(`${API_BASE}/api/audit`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ url }),
      })

      // VARIABLE: data - the parsed JSON body, whether it's a success report or an error object.
      const data = await response.json()

      if (!response.ok) {
        // Backend's GlobalExceptionHandler always returns { error, status } on failure.
        throw new Error(data.error || 'Something went wrong auditing that URL.')
      }

      setReport(data)
    } catch (err) {
      // This catches both thrown errors above AND network-level failures
      // (e.g. backend is down, CORS blocked, no internet).
      setError(err.message === 'Failed to fetch'
        ? 'Could not reach the Page Pulse server. Is the backend running?'
        : err.message)
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <div className="page">
      <header>
        <h1>Page Pulse</h1>
        <p className="subtitle">Paste a URL. Get a quick audit of how it's built.</p>
      </header>

      <form onSubmit={handleSubmit} className="audit-form">
        <input
          type="text"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          placeholder="example.com or https://example.com"
          aria-label="URL to audit"
          required
        />
        <button type="submit" disabled={isLoading}>
          {isLoading ? 'Auditing…' : 'Audit'}
        </button>
      </form>

      {/* CONDITIONAL RENDER: only shows while a request is in flight */}
      {isLoading && <p className="status loading">Fetching and analyzing the page…</p>}

      {/* CONDITIONAL RENDER: only shows if the last request failed */}
      {error && <p className="status error">⚠ {error}</p>}

      {/* CONDITIONAL RENDER: only shows once we have a successful report */}
      {report && (
        <section className="report">
          <h2>{report.title || <em>(no title found)</em>}</h2>
          <p className="report-url">{report.url}</p>

          <div className="metrics-grid">
            <Metric label="HTTP Status" value={report.httpStatus} />
            <Metric label="Response Time" value={`${report.responseTimeMs} ms`} />
            <Metric label="H1 Tags" value={report.h1Count} />
            <Metric label="Images Missing Alt Text" value={report.imagesMissingAlt} />
            <Metric label="Word Count" value={report.wordCount} />
          </div>

          <div className="meta-desc">
            <h3>Meta Description</h3>
            <p>{report.metaDescription || <em>None found</em>}</p>
          </div>
        </section>
      )}

      <footer>
        Built for Digital Heroes Training Task —{' '}
        <a href="https://digitalheroesco.com" target="_blank" rel="noreferrer">
          digitalheroesco.com
        </a>
      </footer>
    </div>
  )
}

// COMPONENT: Metric - a tiny reusable component for one stat box in the grid.
// Pulling this out avoids repeating the same <div> markup 5 times above.
function Metric({ label, value }) {
  return (
    <div className="metric">
      <span className="metric-value">{value}</span>
      <span className="metric-label">{label}</span>
    </div>
  )
}

export default App
