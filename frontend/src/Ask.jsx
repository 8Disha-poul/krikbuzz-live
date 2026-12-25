import { useState } from 'react'

export default function Ask() {
  const [question, setQuestion] = useState('')
  const [answer, setAnswer] = useState('')

  async function ask() {
    const token = localStorage.getItem('token')
    if (!token) return setAnswer('Log in from the Predict Tab')
    setAnswer('Thinking…')
    const res = await fetch('/api/matches/demo/ask', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
      body: JSON.stringify({ question })
    })
    setAnswer(res.ok ? (await res.json()).answer : 'Could not get an answer')
  }

  return (
    <section className="card">
      <h3>Ask the match</h3>
      <input aria-label="Your question" placeholder="Who is the top scorer?" maxLength="200"
        value={question} onChange={e => setQuestion(e.target.value)}
        onKeyDown={e => e.key === 'Enter' && ask()} />
      <button onClick={ask}>Ask</button>
      <p role="status">{answer}</p>
    </section>
  )
}