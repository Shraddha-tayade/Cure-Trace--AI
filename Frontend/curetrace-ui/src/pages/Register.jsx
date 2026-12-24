import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Mail, User, Briefcase } from 'lucide-react'
import AuthLayout from '../components/AuthLayout.jsx'
import PasswordInput from '../components/PasswordInput.jsx'

const empty = { name: '', email: '', role: '', password: '', confirm: '' }

export default function Register() {
  const [form, setForm] = useState(empty)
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
    if (!form.name.trim()) found.name = 'Enter your full name.'
    if (!/^\S+@\S+\.\S+$/.test(form.email)) found.email = 'Enter a valid email address.'
    if (!form.role) found.role = 'Choose your role.'
    if (form.password.length < 8) found.password = 'Use at least 8 characters.'
    if (!form.confirm || form.confirm !== form.password) found.confirm = 'Passwords do not match.'
    setErrors(found)
    if (Object.keys(found).length) return
    // TODO: call the Spring Boot register API here
    setStatus('Details look good. Accounts will be created once the backend is connected.')
  }

  const box = (key) => (errors[key] ? 'input invalid' : 'input')

  return (
    <AuthLayout title="Create your account" subtitle="Start exploring drug repurposing and pharmacogenomics.">
      <form onSubmit={handleSubmit} noValidate>
        <div className="field">
          <label htmlFor="name">Full name</label>
          <div className={box('name')}>
            <User size={18} />
            <input id="name" name="name" autoComplete="name" placeholder="Your name"
              value={form.name} onChange={handleChange} />
          </div>
          {errors.name && <small>{errors.name}</small>}
        </div>

        <div className="field">
          <label htmlFor="email">Email</label>
          <div className={box('email')}>
            <Mail size={18} />
            <input id="email" name="email" type="email" autoComplete="email"
              placeholder="you@example.com" value={form.email} onChange={handleChange} />
          </div>
          {errors.email && <small>{errors.email}</small>}
        </div>

        <div className="field">
          <label htmlFor="role">Role</label>
          <div className={box('role')}>
            <Briefcase size={18} />
            <select id="role" name="role" value={form.role} onChange={handleChange}>
              <option value="">Select your role</option>
              <option value="researcher">Researcher</option>
              <option value="clinician">Clinician</option>
              <option value="student">Student</option>
              <option value="other">Other</option>
            </select>
          </div>
          {errors.role && <small>{errors.role}</small>}
        </div>

        <PasswordInput id="password" label="Password" autoComplete="new-password"
          placeholder="At least 8 characters" value={form.password}
          onChange={handleChange} error={errors.password} />
        <PasswordInput id="confirm" label="Confirm password" autoComplete="new-password"
          placeholder="Type it again" value={form.confirm}
          onChange={handleChange} error={errors.confirm} />

        <button type="submit" className="submit">Create account</button>
        {status && <p className="status" role="status">{status}</p>}
      </form>
      <p className="switch">Already have an account? <Link to="/login">Log in</Link></p>
    </AuthLayout>
  )
}
