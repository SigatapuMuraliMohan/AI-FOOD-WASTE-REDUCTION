import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { inventoryAPI, wasteAPI } from './Api.js'
import { useAuth } from './AuthContext.jsx'
import {
  LineChart, Line, BarChart, Bar,
  XAxis, YAxis, Tooltip, ResponsiveContainer
} from 'recharts'

export default function Dashboard() {
  const { user }                  = useAuth()
  const [summary, setSummary]     = useState(null)
  const [wasteDash, setWasteDash] = useState(null)
  const [highRisk, setHighRisk]   = useState([])
  const [loading, setLoading]     = useState(true)

  useEffect(() => {
    Promise.all([
      inventoryAPI.getSummary(),
      wasteAPI.getDashboard(),
      inventoryAPI.getHighRisk(),
    ]).then(([s, w, h]) => {
      setSummary(s.data)
      setWasteDash(w.data)
      setHighRisk(h.data.slice(0, 5))
    }).catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="loading-screen"><div className="spinner" /></div>

  const trendData    = wasteDash?.last7DaysTrend?.map(d => ({ day: d.date.slice(5), waste: d.quantity })) || []
  const categoryData = wasteDash?.wasteByCategory
    ? Object.entries(wasteDash.wasteByCategory).map(([name, value]) => ({ name, value })) : []

  return (
    <div>
      <div className="page-header">
        <h1>Good day, {user?.fullName?.split(' ')[0]} 👋</h1>
        <p>{user?.restaurantName} — Food waste overview</p>
      </div>

      <div className="stats-grid">
        {[
          { label: 'Total Items',    value: summary?.totalItems      || 0, icon: '🥦', bg: '#d1fae5' },
          { label: 'High Risk',      value: summary?.highRiskItems   || 0, icon: '🔴', bg: '#fee2e2' },
          { label: 'Medium Risk',    value: summary?.mediumRiskItems || 0, icon: '⚠️', bg: '#fef3c7' },
          { label: 'Cost Loss (₹)',  value: wasteDash?.totalCostLoss?.toFixed(0) || 0, icon: '💸', bg: '#fee2e2' },
        ].map(s => (
          <div key={s.label} className="stat-card">
            <div className="stat-icon" style={{ background: s.bg }}>{s.icon}</div>
            <div className="stat-value">{s.value}</div>
            <div className="stat-label">{s.label}</div>
          </div>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 18, marginBottom: 18 }}>
        <div className="card">
          <h3 style={{ fontWeight: 700, marginBottom: 16, fontSize: '0.95rem' }}>📉 Waste Trend — Last 7 Days</h3>
          {trendData.length > 0 ? (
            <ResponsiveContainer width="100%" height={190}>
              <LineChart data={trendData}>
                <XAxis dataKey="day" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Line type="monotone" dataKey="waste" stroke="#10b981" strokeWidth={2} dot={{ r: 4 }} />
              </LineChart>
            </ResponsiveContainer>
          ) : <div className="empty-state"><p>No waste data yet</p></div>}
        </div>

        <div className="card">
          <h3 style={{ fontWeight: 700, marginBottom: 16, fontSize: '0.95rem' }}>🗂️ Waste by Category</h3>
          {categoryData.length > 0 ? (
            <ResponsiveContainer width="100%" height={190}>
              <BarChart data={categoryData}>
                <XAxis dataKey="name" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="value" fill="#10b981" radius={[5, 5, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : <div className="empty-state"><p>No category data yet</p></div>}
        </div>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
          <h3 style={{ fontWeight: 700, fontSize: '0.95rem' }}>🚨 High Risk — Use Immediately</h3>
          <Link to="/inventory" className="btn btn-secondary btn-sm">View All</Link>
        </div>
        {highRisk.length > 0 ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Item</th><th>Category</th><th>Qty</th><th>Expires</th><th>Risk</th></tr>
              </thead>
              <tbody>
                {highRisk.map(item => (
                  <tr key={item.id}>
                    <td style={{ fontWeight: 600 }}>{item.name}</td>
                    <td>{item.category}</td>
                    <td>{item.quantity} {item.unit}</td>
                    <td style={{ fontFamily: 'JetBrains Mono, monospace', fontSize: '0.82rem' }}>{item.expiryDate}</td>
                    <td>
                      <span className={`badge badge-${item.riskLevel?.toLowerCase()}`}>
                        {item.daysUntilExpiry <= 0 ? 'Expired' : `${item.daysUntilExpiry}d left`}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="empty-state">
            <div className="empty-icon">✅</div>
            <p>No high risk items — inventory looks healthy!</p>
          </div>
        )}
      </div>
    </div>
  )
}