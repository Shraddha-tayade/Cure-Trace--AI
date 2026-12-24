import { useState } from 'react'
import { Lock, Eye, EyeOff } from 'lucide-react'

export default function PasswordInput({ label, id, error, ...props }) {
  const [show, setShow] = useState(false)

  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <div className={error ? 'input invalid' : 'input'}>
        <Lock size={18} />
        <input id={id} name={id} type={show ? 'text' : 'password'} aria-invalid={!!error} {...props} />
        <button type="button" className="eye" onClick={() => setShow(!show)}
          aria-label={show ? 'Hide password' : 'Show password'}>
          {show ? <EyeOff size={18} /> : <Eye size={18} />}
        </button>
      </div>
      {error && <small>{error}</small>}
    </div>
  )
}
