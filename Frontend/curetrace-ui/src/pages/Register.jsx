import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Mail, User } from 'lucide-react'
import AuthLayout from '../components/AuthLayout.jsx'
import PasswordInput from '../components/PasswordInput.jsx'

export default function Register() {
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirmPassword: '' })
  const [status, setStatus] = useState('')

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setStatus('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (form.password !== form.confirmPassword) return setStatus('Passwords do not match.')
    setStatus('Creating account...')
    try {
      const res = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      })
      const data = await res.json().catch(() => ({}))
      setStatus(res.ok ? 'Account created. You can log in now.' : data.message || `Registration failed (error ${res.status}).`)
    } catch {
      setStatus('Cannot reach the server.')
    }
  }

  return (
    <AuthLayout title="Create your account" subtitle="Start exploring drug repurposing and pharmacogenomics.">
      <form onSubmit={handleSubmit}>
        <div className="field">
          <label htmlFor="fullName">Full name</label>
          <div className="input">
            <User size={18} />
            <input id="fullName" name="fullName" required placeholder="Your name"
              value={form.fullName} onChange={handleChange} />
          </div>
        </div>
        <div className="field">
          <label htmlFor="email">Email</label>
          <div className="input">
            <Mail size={18} />
            <input id="email" name="email" type="email" required placeholder="you@example.com"
              value={form.email} onChange={handleChange} />
          </div>
        </div>
        <PasswordInput id="password" label="Password" required minLength={8}
          placeholder="At least 8 characters" value={form.password} onChange={handleChange} />
        <PasswordInput id="confirmPassword" label="Confirm password" required
          placeholder="Type it again" value={form.confirmPassword} onChange={handleChange} />
        <button type="submit" className="submit">Create account</button>
        {status && <p className="status" role="status">{status}</p>}
      </form>
      <p className="switch">Already have an account? <Link to="/login">Log in</Link></p>
    </AuthLayout>
  )
}