import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Mail } from 'lucide-react'
import AuthLayout from '../components/AuthLayout.jsx'
import PasswordInput from '../components/PasswordInput.jsx'

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [status, setStatus] = useState('')

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setErrors({ ...errors, [e.target.name]: '' })
    setStatus('')
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    const found = {}
    if (!/^\S+@\S+\.\S+$/.test(form.email)) found.email = 'Enter a valid email address.'
    if (!form.password) found.password = 'Enter your password.'
    setErrors(found)
    if (Object.keys(found).length) return
    // TODO: call the Spring Boot login API here
    setStatus('Details look good. Login will work once the backend is connected.')
  }

  return (
    <AuthLayout title="Welcome back" subtitle="Log in to continue your research.">
      <form onSubmit={handleSubmit} noValidate>
        <div className="field">
          <label htmlFor="email">Email</label>
          <div className={errors.email ? 'input invalid' : 'input'}>
            <Mail size={18} />
            <input id="email" name="email" type="email" autoComplete="email"
              placeholder="you@example.com" value={form.email} onChange={handleChange} />
          </div>
          {errors.email && <small>{errors.email}</small>}
        </div>

        <PasswordInput id="password" label="Password" autoComplete="current-password"
          placeholder="Enter your password" value={form.password}
          onChange={handleChange} error={errors.password} />

        <div className="row">
          <label><input type="checkbox" /> Remember me</label>
        </div>

        <button type="submit" className="submit">Log in</button>
        {status && <p className="status" role="status">{status}</p>}
      </form>
      <p className="switch">New to Cure-Trace? <Link to="/register">Create an account</Link></p>
    </AuthLayout>
  )
}
