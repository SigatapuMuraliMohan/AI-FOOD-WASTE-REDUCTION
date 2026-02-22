import { useEffect, useState } from 'react'
import { inventoryAPI } from './Api.js'

const CATEGORIES = ['Vegetables','Fruits','Dairy','Meat','Seafood','Grains','Bakery','Beverages','Spices','Other']
const UNITS      = ['kg','g','L','ml','pieces','dozen','boxes','cans']
const EMPTY      = { name:'', category:'', quantity:'', unit:'', expiryDate:'', storageLocation:'', notes:'' }

export default function Inventory() {
  const [items, setItems]     = useState([])
  const [summary, setSummary] = useState(null)
  const [filter, setFilter]   = useState('ALL')
  const [showModal, setShowModal] = useState(false)
  const [editItem, setEditItem]   = useState(null)
  const [form, setForm]           = useState(EMPTY)
  const [saving, setSaving]       = useState(false)
  const [loading, setLoading]     = useState(true)

  const load = async () => {
    try {
      const [a, b] = await Promise.all([inventoryAPI.getAll(), inventoryAPI.getSummary()])
      setItems(a.data); setSummary(b.data)
    } catch(e){ console.error(e) }
    setLoading(false)
  }

  useEffect(() => { load() }, [])

  const openAdd  = () => { setForm(EMPTY); setEditItem(null); setShowModal(true) }
  const openEdit = (it) => {
    setForm({ name: it.name, category: it.category, quantity: it.quantity,
      unit: it.unit, expiryDate: it.expiryDate,
      storageLocation: it.storageLocation || '', notes: it.notes || '' })
    setEditItem(it); setShowModal(true)
  }

  const onSubmit = async (e) => {
    e.preventDefault(); setSaving(true)
    try {
      editItem ? await inventoryAPI.update(editItem.id, form)
               : await inventoryAPI.add(form)
      setShowModal(false); load()
    } catch(err){ alert(err.response?.data?.message || 'Error saving') }
    finally { setSaving(false) }
  }

  const onDelete = async (id) => {
    if (!window.confirm('Delete this item?')) return
    try { await inventoryAPI.remove(id); load() }
    catch { alert('Error deleting') }
  }

  const filtered = filter === 'ALL' ? items : items.filter(i => i.riskLevel === filter)

  if (loading) return <div className="loading-screen"><div className="spinner" /></div>

  return (
    <div>
      <div className="page-header" style={{ display:'flex', justifyContent:'space-between', alignItems:'flex-start' }}>
        <div>
          <h1>🥦 Inventory Management</h1>
          <p>Track food items with AI-powered expiry risk scoring</p>
        </div>
        <button className="btn btn-primary" onClick={openAdd}>+ Add Item</button>
      </div>

      {summary && (
        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(5,1fr)' }}>
          {[
            { label:'Total',          value: summary.totalItems,     bg:'#d1fae5', icon:'📦' },
            { label:'High Risk',      value: summary.highRiskItems,  bg:'#fee2e2', icon:'🔴' },
            { label:'Medium Risk',    value: summary.mediumRiskItems,bg:'#fef3c7', icon:'🟡' },
            { label:'Safe',           value: summary.lowRiskItems,   bg:'#d1fae5', icon:'🟢' },
            { label:'Expiring Today', value: summary.expiringToday,  bg:'#fee2e2', icon:'⏰' },
          ].map(s => (
            <div key={s.label} className="stat-card">
              <div className="stat-icon" style={{ background: s.bg }}>{s.icon}</div>
              <div className="stat-value">{s.value}</div>
              <div className="stat-label">{s.label}</div>
            </div>
          ))}
        </div>
      )}

      <div style={{ display:'flex', gap:8, marginBottom:18 }}>
        {['ALL','HIGH','MEDIUM','LOW'].map(f => (
          <button key={f} className={`btn btn-sm ${filter===f?'btn-primary':'btn-secondary'}`}
            onClick={() => setFilter(f)}>
            {f==='ALL'?'All Items':f==='HIGH'?'🔴 High':f==='MEDIUM'?'🟡 Medium':'🟢 Safe'}
          </button>
        ))}
      </div>

      <div className="card">
        {filtered.length > 0 ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th><th>Category</th><th>Qty</th>
                  <th>Storage</th><th>Expiry</th><th>Risk</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map(it => (
                  <tr key={it.id}>
                    <td style={{ fontWeight:600 }}>{it.name}</td>
                    <td>{it.category}</td>
                    <td>{it.quantity} {it.unit}</td>
                    <td>{it.storageLocation || '—'}</td>
                    <td style={{ fontFamily:'JetBrains Mono,monospace', fontSize:'0.8rem' }}>{it.expiryDate}</td>
                    <td>
                      <span className={`badge badge-${it.riskLevel?.toLowerCase()}`}>
                        {it.riskLevel==='HIGH'?'🔴':it.riskLevel==='MEDIUM'?'🟡':'🟢'} {it.riskLevel}
                        {it.daysUntilExpiry > 0 ? ` · ${it.daysUntilExpiry}d` : ' · Expired'}
                      </span>
                    </td>
                    <td>
                      <div style={{ display:'flex', gap:6 }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => openEdit(it)}>Edit</button>
                        <button className="btn btn-danger btn-sm"    onClick={() => onDelete(it.id)}>Del</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="empty-state">
            <div className="empty-icon">🥗</div>
            <p>No items found. Add your first food item!</p>
          </div>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={e => e.target===e.currentTarget && setShowModal(false)}>
          <div className="modal">
            <div className="modal-header">
              <h2>{editItem ? 'Edit Item' : 'Add Food Item'}</h2>
              <button className="modal-close" onClick={() => setShowModal(false)}>✕</button>
            </div>
            <form onSubmit={onSubmit} style={{ display:'flex', flexDirection:'column', gap:14 }}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Item Name</label>
                  <input className="form-control" placeholder="e.g. Tomatoes"
                    value={form.name} onChange={e => setForm({...form, name:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Category</label>
                  <select className="form-control" value={form.category}
                    onChange={e => setForm({...form, category:e.target.value})} required>
                    <option value="">Select</option>
                    {CATEGORIES.map(c => <option key={c}>{c}</option>)}
                  </select>
                </div>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Quantity</label>
                  <input className="form-control" type="number" step="0.1"
                    value={form.quantity} onChange={e => setForm({...form, quantity:e.target.value})} required />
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
                  <label>Expiry Date</label>
                  <input className="form-control" type="date"
                    value={form.expiryDate} onChange={e => setForm({...form, expiryDate:e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Storage Location</label>
                  <input className="form-control" placeholder="e.g. Fridge A"
                    value={form.storageLocation} onChange={e => setForm({...form, storageLocation:e.target.value})} />
                </div>
              </div>
              <div className="form-group">
                <label>Notes</label>
                <input className="form-control" placeholder="Optional"
                  value={form.notes} onChange={e => setForm({...form, notes:e.target.value})} />
              </div>
              <div style={{ display:'flex', gap:10, justifyContent:'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : editItem ? 'Update' : 'Add Item'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}