import { useState } from 'react'

export default function Chat({ messages }) {
  const [text, setText] = useState('')
  const [note, setNote] = useState('')

  async function send() {
    const token = localStorage.getItem('token')
    if (!token) return setNote('Log in from the Predict Tab')
    const res = await fetch('/api/matches/demo/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
      body: JSON.stringify({ text })
    })
    if (res.ok) { setText(''); setNote('') }
    else setNote(res.status === 429 ? 'Too fast, wait a few seconds'
  : res.status === 422 ? 'Blocked: please keep it friendly' : 'Message not sent')
  }

  return (
    <section className="card">
      <h3>Fan chat</h3>
      {messages.length === 0 && <p>No messages yet.</p>}
      <ul>{messages.map(m => <li key={m.id}><strong>{m.userName}:</strong> {m.text}</li>)}</ul>
      <input aria-label="Chat message" maxLength="200" value={text}
        onChange={e => setText(e.target.value)}
        onKeyDown={e => e.key === 'Enter' && send()} />
      <button onClick={send}>Send</button>
      <p role="status">{note}</p>
    </section>
  )
}