import { useEffect, useState } from 'react'

export default function Predictions({ ball }) {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [message, setMessage] = useState('')
  const [leaders, setLeaders] = useState([])

  useEffect(() => {
    fetch('/api/matches/demo/leaderboard')
      .then(r => r.json()).then(d => setLeaders(d.leaderboard))
      .catch(() => setMessage('Could not load leaderboard'))
  }, [ball.nextOver])

  async function post(url, body) {
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
      body: JSON.stringify(body)
    })
    if (res.status === 401) logout()
    return res
  }

  function logout() { localStorage.removeItem('token'); setToken(null) }

  async function enter(type) {
    const res = await post(`/api/auth/${type}`, form)
    if (!res.ok) return setMessage('Check your details (password: 6+ characters)')
    const data = await res.json()
    localStorage.setItem('token', data.token)
    setToken(data.token)
    setMessage('')
  }

  async function predict(bucket) {
    const res = await post('/api/matches/demo/predictions',
      { innings: ball.nextInnings, over: ball.nextOver, bucket })
    setMessage(res.ok ? `Saved ${bucket}` : 'Already predicted, or the over has started')
  }

  const field = (key, type) => (
    <input type={type} placeholder={key} aria-label={key} value={form[key]}
      onChange={e => setForm({ ...form, [key]: e.target.value })} />
  )

  return (
    <section className="card">
      {token ? (
        <>
          <h3>Runs in innings {ball.nextInnings}, over {ball.nextOver}?</h3>
          {['0-5', '6-10', '11+'].map(x => <button key={x} onClick={() => predict(x)}>{x}</button>)}
          <button onClick={logout}>Log out</button>
        </>
      ) : (
        <>
          <h3>Log in to predict</h3>
          {field('name', 'text')}{field('email', 'email')}{field('password', 'password')}
          <button onClick={() => enter('login')}>Log in</button>
          <button onClick={() => enter('signup')}>Sign up</button>
        </>
      )}
      <p role="status">{message}</p>
      <h3>Leaderboard</h3>
      {leaders.length === 0 ? <p>No predictions yet.</p> :
        <ol>{leaders.map((l, i) => <li key={i}>{l.name}: {l.points}</li>)}</ol>}
    </section>
  )
}