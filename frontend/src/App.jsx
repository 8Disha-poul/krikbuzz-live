import { useEffect, useState } from 'react'
import Predictions from './Predictions'
import Chat from './Chat'
import Ask from './Ask'

const PER_PAGE = 6
const TABS = [['live', '🏏 Live'], ['predict', '🎯 Predict'], ['chat', '💬 Chat'], ['ask', '🤖 Ask']]

const label = x => x.wicket ? 'W' : x.extra === 'wide' ? 'Wd' : x.extra ? 'Nb' : x.runs
const colour = x => x.wicket ? 'wicket' : x.extra ? 'extra' : x.runs >= 4 ? 'boundary' : ''

export default function App() {
  const [balls, setBalls] = useState([])   // newest first
  const [online, setOnline] = useState(false)
  const [page, setPage] = useState(0)
  const [messages, setMessages] = useState([])
  const [tab, setTab] = useState('live')

  const addMessages = list => setMessages(old =>
    [...new Map([...old, ...list].map(m => [m.id, m])).values()]
      .sort((x, y) => y.id - x.id).slice(0, 10))

  useEffect(() => {
    let ws, timer, lastSeq = 0, stopped = false
    fetch('/api/matches/demo/chat').then(r => r.json())
      .then(d => addMessages(d.messages)).catch(() => {})

    function connect() {
      const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
      const since = lastSeq ? `&since=${lastSeq}` : ''
      ws = new WebSocket(`${protocol}://${location.host}/ws?matchId=demo${since}`)
      ws.onopen = () => setOnline(true)
      ws.onmessage = e => {
        const msg = JSON.parse(e.data)
        if (msg.type === 'chat') return addMessages([msg])
        if (msg.type === 'commentary') return setBalls(old =>
          old.map(x => x.seq === msg.seq ? { ...x, commentary: msg.text } : x))
        if (msg.type !== 'ball' || msg.seq <= lastSeq) return
        lastSeq = msg.seq
        setBalls(old => [msg, ...old].slice(0, 60))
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
  const pages = Math.max(1, Math.ceil(balls.length / PER_PAGE))
  const shown = balls.slice(page * PER_PAGE, (page + 1) * PER_PAGE)
  const thisOver = b ? balls.filter(x => x.matchNo === b.matchNo &&
    x.innings === b.innings && x.overNo === b.overNo).reverse() : []

  return (
    <>
      <header>
        <h1>🏏 Krikbuzz Live</h1>
        <span role="status">{online ? '🟢 Live' : '🔴 Reconnecting…'}</span>
      </header>

      <main>
        {!b ? <p className="card">Waiting for the next ball…</p> : (
          <>
            <section className="scoreboard" aria-label="Scoreboard">
              <h2>{b.innings === 1 ? 'Pune Panthers' : 'Solapur Strikers'}</h2>
              <p className="score">{b.totalRuns}/{b.totalWickets}</p>
              <p>Overs {Math.floor(b.legalBalls / 6)}.{b.legalBalls % 6} · Run rate {b.runRate}
                {b.innings === 2 && ` · Target ${b.target}`}</p>
              <div className="over" aria-label="This over">
                {thisOver.map(x => <span key={x.seq} className={`badge ${colour(x)}`}>{label(x)}</span>)}
              </div>
            </section>

            <div hidden={tab !== 'live'}>
              <section className="card">
                <h3>Ball by ball</h3>
                <ul>
                  {shown.map(x => (
                    <li key={x.seq}>
                      <span className={`badge ${colour(x)}`}>{label(x)}</span>
                      <span>
                        <strong>{x.overNo}.{x.ballNo}</strong> {x.bowler} to {x.striker}
                        {x.commentary && <small>{x.commentary}</small>}
                      </span>
                    </li>
                  ))}
                </ul>
                <nav className="pager" aria-label="Ball pages">
                  <button disabled={page === 0} onClick={() => setPage(page - 1)}>← Newer</button>
                  <span>{page + 1} / {pages}</span>
                  <button disabled={page >= pages - 1} onClick={() => setPage(page + 1)}>Older →</button>
                </nav>
              </section>
            </div>
            <div hidden={tab !== 'predict'}><Predictions ball={b} /></div>
            <div hidden={tab !== 'chat'}><Chat messages={messages} /></div>
            <div hidden={tab !== 'ask'}><Ask /></div>
          </>
        )}
      </main>

      <nav className="tabs" aria-label="Sections">
        {TABS.map(([id, name]) =>
          <button key={id} aria-pressed={tab === id} onClick={() => setTab(id)}>{name}</button>)}
      </nav>
    </>
  )
}