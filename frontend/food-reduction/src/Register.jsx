import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext.jsx'

export default function Register() {
  const [form, setForm] = useState({
    fullName: '', email: '', password: '',
    restaurantName: '', restaurantAddress: '', phone: ''
  })
  const [error, setError]     = useState('')
  const [loading, setLoading] = useState(false)
  const { register }          = useAuth()
  const navigate              = useNavigate()

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await register(form)
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-left">
        <div className="auth-brand">
          <div className="brand-logo">🌿</div>
          <h1>FoodGuard AI</h1>
          <p>Join restaurants reducing food waste with AI</p>
        </div>
        <div className="auth-features">
          <div className="feature-item"><span>💰</span> Save up to 30% on food costs</div>
          <div className="feature-item"><span>🌍</span> Reduce environmental impact</div>
          <div className="feature-item"><span>📊</span> Data-driven decisions</div>
          <div className="feature-item"><span>⚡</span> Real-time AI predictions</div>
        </div>
      </div>

      <div className="auth-right">
        <div className="auth-card">
          <div className="auth-card-header">
            <h2>Create Account</h2>
            <p>Register your restaurant to get started</p>
          </div>

          {error && <div className="auth-error">{error}</div>}

          <form onSubmit={onSubmit} className="auth-form">
            <div className="form-grid">
              <div className="form-group">
                <label>Full Name</label>
                <input className="form-control" name="fullName"
                  placeholder="Chef John" value={form.fullName} onChange={onChange} required />
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input className="form-control" name="phone"
                  placeholder="+91 99999 99999" value={form.phone} onChange={onChange} />
              </div>
            </div>
            <div className="form-group">
              <label>Email Address</label>
              <input className="form-control" type="email" name="email"
                placeholder="chef@restaurant.com" value={form.email} onChange={onChange} required />
            </div>
            <div className="form-group">
              <label>Password</label>
              <input className="form-control" type="password" name="password"
                placeholder="Min. 6 characters" value={form.password}
                onChange={onChange} required minLength={6} />
            </div>
            <div className="form-group">
              <label>Restaurant Name</label>
              <input className="form-control" name="restaurantName"
                placeholder="The Green Kitchen" value={form.restaurantName} onChange={onChange} required />
            </div>
            <div className="form-group">
              <label>Restaurant Address</label>
              <input className="form-control" name="restaurantAddress"
                placeholder="123 Main Street, Hyderabad"
                value={form.restaurantAddress} onChange={onChange} />
            </div>
            <button type="submit" className="btn btn-primary auth-submit" disabled={loading}>
              {loading ? 'Creating Account...' : 'Create Account'}
            </button>
          </form>

          <div className="auth-footer">
            Already have an account? <Link to="/login">Sign in</Link>
          </div>
        </div>
      </div>
    </div>
  )
}