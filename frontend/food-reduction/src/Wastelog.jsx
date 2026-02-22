import { useEffect, useState } from 'react'
import { wasteAPI } from './Api.js'
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, LineChart, Line, XAxis, YAxis } from 'recharts'

const REASONS  = ['Expired','Over-prepared','Spoiled','Damaged','Returned','Quality issues','Other']
const CATS     = ['Vegetables','Fruits','Dairy','Meat','Seafood','Grains','Bakery','Other']
const UNITS    = ['kg','g','L','pieces','boxes']
const COLORS   = ['#10b981','#f59e0b','#ef4444','#6366f1','#ec4899','#8b5cf6','#14b8a6']

export default function WasteLog() {
  const [logs, setLogs]           = useState([])
  const [dash, setDash]           = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [saving, setSaving]       = useState(false)
  const [loading, setLoading]     = useState(true)
  const [form, setForm] = useState({
    foodName:'', category:'', quantityWasted:'', unit:'',
    reason:'', estimatedCostLoss:'',
    wasteDate: new Date().toISOString().split('T')[0]
  })

  const load = async () => {
    try {
      const [a, b] = await Promise.all([wasteAPI.getAll(), wasteAPI.getDashboard()])
      setLogs(a.data); setDash(b.data)
    } catch(e){ console.error(e) }
    setLoading(false)
  }

  useEffect(() => { load() }, [])

  const onSubmit = async (e) => {
    e.preventDefault(); setSaving(true)
    try { await wasteAPI.add(form); setShowModal(false); load() }
    catch { alert('Error saving') }
    finally { setSaving(false) }
  }

  const pieData   = dash?.wasteByCategory
    ? Object.entries(dash.wasteByCategory).map(([name, value]) => ({ name, value })) : []
  const trendData = dash?.last7DaysTrend?.map(d => ({ day: d.date.slice(5), waste: d.quantity })) || []

  if (loading) return <div className="loading-screen"><div className="spinner" /></div>

  return (
    <div>
      <div className="page-header" style={{ display:'flex', justifyContent:'space-between', alignItems:'flex-start' }}>
        <div>
          <h1>📉 Waste Log & Analytics</h1>
          <p>Track what&apos;s wasted, why, and how to reduce it</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Log Waste</button>
      </div>

      {dash && (
        <div className="stats-grid" style={{ gridTemplateColumns:'repeat(4,1fr)' }}>
          {[
            { label:'Total Wasted', value:`${dash.totalQuantityWasted?.toFixed(1)} units`, icon:'🗑️', bg:'#fee2e2' },
            { label:'Cost Loss',    value:`₹${dash.totalCostLoss?.toFixed(0)}`,            icon:'💸', bg:'#fef3c7' },
            { label:'Total Logs',   value: dash.totalLogs,                                 icon:'📋', bg:'#d1fae5' },
            { label:'Most Wasted',  value: dash.mostWastedItem,                            icon:'⚠️', bg:'#fef3c7' },
          ].map(s => (
            <div key={s.label} className="stat-card">
              <div className="stat-icon" style={{ background:s.bg }}>{s.icon}</div>
              <div className="stat-value" style={{ fontSize:s.label==='Most Wasted'?'0.95rem':'1.6rem' }}>{s.value}</div>
              <div className="stat-label">{s.label}</div>
            </div>
          ))}
        </div>
      )}

      <div style={{ display:'grid', gridTemplateColumns:'1fr 1fr', gap:18, marginBottom:18 }}>
        <div className="card">
          <h3 style={{ fontWeight:700, marginBottom:16, fontSize:'0.95rem' }}>🍕 Waste by Category</h3>
          {pieData.length > 0 ? (
            <>
              <ResponsiveContainer width="100%" height={190}>
                <PieChart>
                  <Pie data={pieData} cx="50%" cy="50%" innerRadius={55} outerRadius={85}
                    dataKey="value" paddingAngle={3}>
                    {pieData.map((_, i) => <Cell key={i} fill={COLORS[i%COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
              <div style={{ display:'flex', flexWrap:'wrap', gap:8, marginTop:10 }}>
                {pieData.map((d, i) => (
                  <span key={d.name} style={{ display:'flex', alignItems:'center', gap:5,
                    fontSize:'0.75rem', color:'#475569' }}>
                    <span style={{ width:9, height:9, borderRadius:'50%',
                      background:COLORS[i%COLORS.length], display:'inline-block' }} />
                    {d.name}
                  </span>
                ))}
              </div>
            </>
          ) : <div className="empty-state"><p>No data yet</p></div>}
        </div>

        <div className="card">
          <h3 style={{ fontWeight:700, marginBottom:16, fontSize:'0.95rem' }}>📆 7-Day Trend</h3>
          <ResponsiveContainer width="100%" height={210}>
            <LineChart data={trendData}>
              <XAxis dataKey="day" tick={{ fontSize:11 }} />
              <YAxis tick={{ fontSize:11 }} />
              <Tooltip />
              <Line type="monotone" dataKey="waste" stroke="#ef4444" strokeWidth={2} dot={{ r:4 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="card">
        <h3 style={{ fontWeight:700, marginBottom:16, fontSize:'0.95rem' }}>📝 All Waste Logs</h3>
        {logs.length > 0 ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Date</th><th>Item</th><th>Category</th><th>Qty</th><th>Reason</th><th>Cost</th></tr>
              </thead>
              <tbody>
                {logs.map(log => (
                  <tr key={log.id}>
                    <td style={{ fontFamily:'JetBrains Mono,monospace', fontSize:'0.8rem' }}>{log.wasteDate}</td>
                    <td style={{ fontWeight:600 }}>{log.foodName}</td>
                    <td>{log.category}</td>
                    <td>{log.quantityWasted} {log.unit}</td>
                    <td><span style={{ padding:'2px 9px', borderRadius:20,
                      background:'#f1f5f9', fontSize:'0.76rem' }}>{log.reason}</span></td>
                    <td style={{ color:'#ef4444', fontWeight:600 }}>
                      {log.estimatedCostLoss ? `₹${log.estimatedCostLoss}` : '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="empty-state">
            <div className="empty-icon">✅</div>
            <p>No waste logged yet — great job!</p>
          </div>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={e => e.target===e.currentTarget && setShowModal(false)}>
          <div className="modal">
            <div className="modal-header">
              <h2>Log Food Waste</h2>
              <button className="modal-close" onClick={() => setShowModal(false)}>✕</button>
            </div>
            <form onSubmit={onSubmit} style={{ display:'flex', flexDirection:'column', gap:14 }}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Food Name</label>
                  <input className="form-control" placeholder="e.g. Tomatoes"
                    value={form.foodName} onChange={e => setForm({...form, foodName:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Category</label>
                  <select className="form-control" value={form.category}
                    onChange={e => setForm({...form, category:e.target.value})} required>
                    <option value="">Select</option>
                    {CATS.map(c => <option key={c}>{c}</option>)}
                  </select>
                </div>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Quantity</label>
                  <input className="form-control" type="number" step="0.1"
                    value={form.quantityWasted} onChange={e => setForm({...form, quantityWasted:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Unit</label>
                  <select className="form-control" value={form.unit}
                    onChange={e => setForm({...form, unit:e.target.value})} required>
                    <option value="">Select</option>
                    {UNITS.map(u => <option key={u}>{u}</option>)}
                  </select>
                </div>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Reason</label>
                  <select className="form-control" value={form.reason}
                    onChange={e => setForm({...form, reason:e.target.value})} required>
                    <option value="">Select</option>
                    {REASONS.map(r => <option key={r}>{r}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Cost Loss (₹)</label>
                  <input className="form-control" type="number" step="0.01" placeholder="0.00"
                    value={form.estimatedCostLoss} onChange={e => setForm({...form, estimatedCostLoss:e.target.value})} />
                </div>
              </div>
              <div className="form-group">
                <label>Date</label>
                <input className="form-control" type="date"
                  value={form.wasteDate} onChange={e => setForm({...form, wasteDate:e.target.value})} required />
              </div>
              <div style={{ display:'flex', gap:10, justifyContent:'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : 'Log Waste'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}