import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Mail } from 'lucide-react'
import AuthLayout from '../components/AuthLayout.jsx'
import PasswordInput from '../components/PasswordInput.jsx'

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' })
  const [status, setStatus] = useState('')

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setStatus('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setStatus('Logging in...')
    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      })
      const data = await res.json().catch(() => ({}))
      setStatus(res.ok ? 'Login successful.' : data.message || `Login failed (error ${res.status}).`)
    } catch {
      setStatus('Cannot reach the server.')
    }
  }

  return (
    <AuthLayout title="Welcome back" subtitle="Log in to continue your research.">
      <form onSubmit={handleSubmit}>
        <div className="field">
          <label htmlFor="email">Email</label>
          <div className="input">
            <Mail size={18} />
            <input id="email" name="email" type="email" required placeholder="you@example.com"
              value={form.email} onChange={handleChange} />
          </div>
        </div>
        <PasswordInput id="password" label="Password" required placeholder="Enter your password"
          value={form.password} onChange={handleChange} />
        <button type="submit" className="submit">Log in</button>
        {status && <p className="status" role="status">{status}</p>}
      </form>
      <p className="switch">New to Cure-Trace? <Link to="/register">Create an account</Link></p>
    </AuthLayout>
  )
}