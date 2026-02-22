import { useEffect, useState } from 'react'
import { predictionAPI } from './Api.js'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts'

const CATS = ['Vegetables','Fruits','Dairy','Meat','Seafood','Grains','Bakery','Other']

export default function Prediction() {
  const [history, setHistory]         = useState([])
  const [tracked, setTracked]         = useState([])
  const [prediction, setPrediction]   = useState(null)
  const [loading, setLoading]         = useState(true)
  const [predicting, setPredicting]   = useState(false)
  const [showModal, setShowModal]     = useState(false)
  const [saving, setSaving]           = useState(false)

  const today    = new Date().toISOString().split('T')[0]
  const tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0]

  const [recForm, setRecForm] = useState({
    foodItem:'', category:'', quantityProduced:'',
    quantitySold:'', quantityWasted:'', recordDate: today, notes:''
  })
  const [predForm, setPredForm] = useState({ foodItem:'', targetDate: tomorrow })

  const load = async () => {
    try {
      const [h, t] = await Promise.all([predictionAPI.getHistory(), predictionAPI.getTrackedItems()])
      setHistory(h.data); setTracked(t.data)
    } catch(e){ console.error(e) }
    setLoading(false)
  }

  useEffect(() => { load() }, [])

  const onAddRecord = async (e) => {
    e.preventDefault(); setSaving(true)
    try { await predictionAPI.addRecord(recForm); setShowModal(false); load() }
    catch { alert('Error saving record') }
    finally { setSaving(false) }
  }

  const onPredict = async (e) => {
    e.preventDefault(); setPredicting(true)
    try { const r = await predictionAPI.predict(predForm); setPrediction(r.data) }
    catch { alert('Prediction failed') }
    finally { setPredicting(false) }
  }

  const chartData = history.slice(0, 14).reverse().map(r => ({
    date: r.recordDate.slice(5),
    produced: r.quantityProduced, sold: r.quantitySold, wasted: r.quantityWasted
  }))

  if (loading) return <div className="loading-screen"><div className="spinner" /></div>

  return (
    <div>
      <div className="page-header" style={{ display:'flex', justifyContent:'space-between', alignItems:'flex-start' }}>
        <div>
          <h1>🔮 Food Preparation Prediction</h1>
          <p>AI predicts how much to prepare using sales + production history</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Add Record</button>
      </div>

      <div style={{ display:'grid', gridTemplateColumns:'1fr 1.4fr', gap:18, marginBottom:18 }}>
        <div className="card">
          <h3 style={{ fontWeight:700, marginBottom:18, fontSize:'0.95rem' }}>🎯 Get AI Prediction</h3>
          <form onSubmit={onPredict} style={{ display:'flex', flexDirection:'column', gap:14 }}>
            <div className="form-group">
              <label>Food Item</label>
              <input className="form-control" placeholder="e.g. Chicken Biryani"
                list="tracked-list"
                value={predForm.foodItem}
                onChange={e => setPredForm({...predForm, foodItem:e.target.value})} required />
              <datalist id="tracked-list">
                {tracked.map(t => <option key={t} value={t} />)}
              </datalist>
            </div>
            <div className="form-group">
              <label>Target Date</label>
              <input className="form-control" type="date"
                value={predForm.targetDate}
                onChange={e => setPredForm({...predForm, targetDate:e.target.value})} required />
            </div>
            <button type="submit" className="btn btn-primary" disabled={predicting}>
              {predicting ? 'Predicting...' : '🔮 Predict'}
            </button>
          </form>

          {prediction && (
            <div style={{ marginTop:20, padding:18, background:'#ecfdf5',
              borderRadius:10, border:'1px solid #a7f3d0' }}>
              <div style={{ fontSize:'0.72rem', fontWeight:700, color:'#059669',
                textTransform:'uppercase', marginBottom:10 }}>AI Prediction</div>
              <div style={{ fontSize:'1.9rem', fontWeight:700, color:'#065f46',
                fontFamily:'JetBrains Mono,monospace' }}>
                {prediction.predictedQuantity} units
              </div>
              <div style={{ fontSize:'0.83rem', color:'#475569', marginTop:3 }}>
                {prediction.foodItem} · {prediction.dayOfWeek}
              </div>
              <div style={{ display:'flex', gap:8, marginTop:10, flexWrap:'wrap' }}>
                <span style={{ fontSize:'0.78rem', padding:'3px 9px', background:'white',
                  borderRadius:7, color:'#475569' }}>
                  📊 Avg: {prediction.averageSalesRate}/day
                </span>
                <span style={{ fontSize:'0.78rem', padding:'3px 9px', background:'white',
                  borderRadius:7, color: prediction.confidence==='High'?'#059669':prediction.confidence==='Medium'?'#f59e0b':'#94a3b8' }}>
                  {prediction.confidence==='High'?'✅':prediction.confidence==='Medium'?'⚠️':'❓'} {prediction.confidence}
                </span>
              </div>
              <p style={{ fontSize:'0.82rem', color:'#475569', marginTop:10, lineHeight:1.6 }}>
                {prediction.recommendation}
              </p>
              <div style={{ fontSize:'0.75rem', color:'#94a3b8', marginTop:6 }}>
                Based on {prediction.dataPointsUsed} records
              </div>
            </div>
          )}
        </div>

        <div className="card">
          <h3 style={{ fontWeight:700, marginBottom:18, fontSize:'0.95rem' }}>📈 Production vs Sales vs Waste</h3>
          {chartData.length > 0 ? (
            <ResponsiveContainer width="100%" height={270}>
              <BarChart data={chartData}>
                <XAxis dataKey="date" tick={{ fontSize:11 }} />
                <YAxis tick={{ fontSize:11 }} />
                <Tooltip />
                <Bar dataKey="produced" fill="#10b981" name="Produced" radius={[4,4,0,0]} />
                <Bar dataKey="sold"     fill="#6ee7b7" name="Sold"     radius={[4,4,0,0]} />
                <Bar dataKey="wasted"   fill="#fca5a5" name="Wasted"   radius={[4,4,0,0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state">
              <div className="empty-icon">📊</div>
              <p>Add daily records to see production trends</p>
            </div>
          )}
        </div>
      </div>

      <div className="card">
        <h3 style={{ fontWeight:700, marginBottom:18, fontSize:'0.95rem' }}>📋 Production History</h3>
        {history.length > 0 ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Date</th><th>Day</th><th>Item</th><th>Produced</th><th>Sold</th><th>Wasted</th><th>Efficiency</th></tr>
              </thead>
              <tbody>
                {history.map(r => (
                  <tr key={r.id}>
                    <td style={{ fontFamily:'JetBrains Mono,monospace', fontSize:'0.8rem' }}>{r.recordDate}</td>
                    <td>{r.dayOfWeek?.slice(0,3)}</td>
                    <td style={{ fontWeight:600 }}>{r.foodItem}</td>
                    <td>{r.quantityProduced}</td>
                    <td style={{ color:'#059669' }}>{r.quantitySold}</td>
                    <td style={{ color:'#ef4444' }}>{r.quantityWasted}</td>
                    <td>
                      <span className={`badge ${r.efficiencyRate>=80?'badge-low':r.efficiencyRate>=60?'badge-medium':'badge-high'}`}>
                        {r.efficiencyRate}%
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="empty-state">
            <div className="empty-icon">📊</div>
            <p>No records yet. Add your first daily record!</p>
          </div>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={e => e.target===e.currentTarget && setShowModal(false)}>
          <div className="modal">
            <div className="modal-header">
              <h2>Add Production Record</h2>
              <button className="modal-close" onClick={() => setShowModal(false)}>✕</button>
            </div>
            <form onSubmit={onAddRecord} style={{ display:'flex', flexDirection:'column', gap:14 }}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Food Item</label>
                  <input className="form-control" placeholder="e.g. Biryani"
                    value={recForm.foodItem}
                    onChange={e => setRecForm({...recForm, foodItem:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Category</label>
                  <select className="form-control" value={recForm.category}
                    onChange={e => setRecForm({...recForm, category:e.target.value})} required>
                    <option value="">Select</option>
                    {CATS.map(c => <option key={c}>{c}</option>)}
                  </select>
                </div>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Produced</label>
                  <input className="form-control" type="number" step="0.1"
                    value={recForm.quantityProduced}
                    onChange={e => setRecForm({...recForm, quantityProduced:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Sold</label>
                  <input className="form-control" type="number" step="0.1"
                    value={recForm.quantitySold}
                    onChange={e => setRecForm({...recForm, quantitySold:e.target.value})} required />
                </div>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Wasted</label>
                  <input className="form-control" type="number" step="0.1"
                    value={recForm.quantityWasted}
                    onChange={e => setRecForm({...recForm, quantityWasted:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Date</label>
                  <input className="form-control" type="date"
                    value={recForm.recordDate}
                    onChange={e => setRecForm({...recForm, recordDate:e.target.value})} required />
                </div>
              </div>
              <div style={{ display:'flex', gap:10, justifyContent:'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : 'Add Record'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}