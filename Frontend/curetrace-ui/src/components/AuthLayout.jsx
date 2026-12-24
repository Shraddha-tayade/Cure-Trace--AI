import { Link } from 'react-router-dom'
import { Dna, ArrowLeft } from 'lucide-react'
import './auth.css'

const nodes = [
  ['Drug', 'An approved medicine'],
  ['Target', 'The protein it acts on'],
  ['Gene', 'Variants that change response'],
  ['Disease', 'A possible new use'],
]

export default function AuthLayout({ title, subtitle, children }) {
  return (
    <div className="auth-page">
      <aside className="auth-side">
        <Link to="/" className="brand">
          <span className="brand-mark"><Dna size={22} /></span>
          Cure-Trace
        </Link>
        <div>
          <h2>Trace the path from a known drug to a new possibility.</h2>
          <ol className="trace">
            {nodes.map(([name, text]) => (
              <li key={name}><b>{name}</b><span>{text}</span></li>
            ))}
          </ol>
        </div>
        <p className="note">For research support. Not a substitute for medical advice.</p>
      </aside>

      <main className="auth-main">
        <Link to="/" className="back"><ArrowLeft size={16} /> Back to home</Link>
        <div className="auth-card">
          <Link to="/" className="brand brand-mobile">
            <span className="brand-mark"><Dna size={22} /></span>
            Cure-Trace
          </Link>
          <h1>{title}</h1>
          <p className="sub">{subtitle}</p>
          {children}
        </div>
      </main>
    </div>
  )
}
