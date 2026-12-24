import { useEffect, useState } from 'react'
import Predictions from './Predictions'
export default function App() {
  const [balls, setBalls] = useState([])   // newest first
  const [online, setOnline] = useState(false)

  useEffect(() => {
    let ws, timer, lastSeq = 0, stopped = false

    function connect() {
      const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
      const since = lastSeq ? `&since=${lastSeq}` : ''
      ws = new WebSocket(`${protocol}://${location.host}/ws?matchId=demo${since}`)
      ws.onopen = () => setOnline(true)
      ws.onmessage = e => {
        const msg = JSON.parse(e.data)
        if (msg.type !== 'ball' || msg.seq <= lastSeq) return
        lastSeq = msg.seq
        setBalls(old => [msg, ...old].slice(0, 30))
      }
      ws.onclose = () => {
        if (stopped) return
        setOnline(false)
        timer = setTimeout(connect, 2000)
      }
    }

    connect()
    return () => { stopped = true; clearTimeout(timer); ws.close() }
  }, [])

  const b = balls[0]

  return (
    <main>
      <h1>Krikbuzz Live</h1>
      <p role="status">{online ? '🟢 Live' : 'Reconnecting…'}</p>

      {!b ? <p>Waiting for the next ball…</p> : (
        <>
          <section className="card" aria-label="Scoreboard">
            <h2>{b.innings === 1 ? 'Pune Panthers' : 'Solapur Strikers'}</h2>
            <p className="score">{b.totalRuns}/{b.totalWickets}</p>
            <p>Overs {Math.floor(b.legalBalls / 6)}.{b.legalBalls % 6} · RR {b.runRate}</p>
            {b.innings === 2 && <p>Target {b.target}</p>}
          </section>
          <Predictions ball={b} />
          <ul aria-label="Ball by ball">
            {balls.map(x => (
              <li key={x.seq} className="card">
                <strong>{x.overNo}.{x.ballNo}</strong> {x.bowler} to {x.striker}:{' '}
                {x.wicket ? 'WICKET' : x.extra ? x.extra : `${x.runs} run(s)`}
              </li>
            ))}
          </ul>
        </>
      )}
    </main>
  )
}