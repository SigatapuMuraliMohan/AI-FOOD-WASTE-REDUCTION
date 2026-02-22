import { useEffect, useState } from 'react'
import { recipeAPI } from './Api.js'

export default function Recipes() {
  const [recipes, setRecipes]   = useState([])
  const [loading, setLoading]   = useState(true)
  const [selected, setSelected] = useState(null)

  useEffect(() => {
    recipeAPI.getSuggestions()
      .then(r => setRecipes(r.data))
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="loading-screen"><div className="spinner" /></div>

  return (
    <div>
      <div className="page-header">
        <h1>👨‍🍳 AI Recipe Suggestions</h1>
        <p>Recipes ranked by expiring ingredients — reduce waste by cooking smart</p>
      </div>

      {recipes.length === 0 ? (
        <div className="card">
          <div className="empty-state">
            <div className="empty-icon">🥗</div>
            <p>Add inventory items to get AI recipe suggestions!</p>
          </div>
        </div>
      ) : (
        <div style={{ display:'grid', gridTemplateColumns:'repeat(auto-fill,minmax(300px,1fr))', gap:18 }}>
          {recipes.map((recipe, i) => (
            <div key={i} className="card" style={{ cursor:'pointer', position:'relative' }}
              onClick={() => setSelected(selected?.name === recipe.name ? null : recipe)}>

              {recipe.usesExpiringItems && (
                <span style={{ position:'absolute', top:14, right:14,
                  background:'#fee2e2', color:'#ef4444', padding:'2px 9px',
                  borderRadius:20, fontSize:'0.7rem', fontWeight:700 }}>
                  ⚡ USE EXPIRING
                </span>
              )}

              <div style={{ display:'flex', alignItems:'center', gap:12, marginBottom:12 }}>
                <div style={{ width:48, height:48, borderRadius:12, background:'#ecfdf5',
                  display:'flex', alignItems:'center', justifyContent:'center',
                  fontSize:24, flexShrink:0 }}>🍽️</div>
                <div>
                  <div style={{ fontWeight:700, fontSize:'0.95rem' }}>{recipe.name}</div>
                  <div style={{ display:'flex', gap:8, marginTop:3 }}>
                    <span style={{ fontSize:'0.73rem', color:'#64748b' }}>⏱ {recipe.cookingTime}min</span>
                    <span style={{ fontSize:'0.73rem', color:'#64748b' }}>• {recipe.difficulty}</span>
                    <span style={{ fontSize:'0.73rem', color:'#64748b' }}>• {recipe.servings} srv</span>
                  </div>
                </div>
              </div>

              <div style={{ marginBottom:10 }}>
                <div style={{ display:'flex', justifyContent:'space-between', marginBottom:5 }}>
                  <span style={{ fontSize:'0.73rem', color:'#64748b' }}>
                    Match ({recipe.availableCount}/{recipe.totalIngredients})
                  </span>
                  <span style={{ fontSize:'0.73rem', fontWeight:700, color:'#059669' }}>
                    {recipe.matchScore}%
                  </span>
                </div>
                <div style={{ height:5, background:'#f1f5f9', borderRadius:3 }}>
                  <div style={{ height:'100%', borderRadius:3,
                    background: recipe.matchScore>70?'#10b981':recipe.matchScore>50?'#f59e0b':'#94a3b8',
                    width:`${recipe.matchScore}%`, transition:'width 0.5s' }} />
                </div>
              </div>

              <div style={{ display:'flex', flexWrap:'wrap', gap:5 }}>
                {recipe.requiredIngredients.slice(0,4).map((ing, j) => (
                  <span key={j} style={{ padding:'2px 9px', borderRadius:20,
                    background:'#f1f5f9', color:'#475569', fontSize:'0.72rem' }}>{ing}</span>
                ))}
                {recipe.requiredIngredients.length > 4 && (
                  <span style={{ fontSize:'0.72rem', color:'#94a3b8', padding:'2px 6px' }}>
                    +{recipe.requiredIngredients.length - 4} more
                  </span>
                )}
              </div>

              {selected?.name === recipe.name && (
                <div style={{ marginTop:14, paddingTop:14, borderTop:'1px solid #f1f5f9' }}>
                  <div style={{ fontSize:'0.82rem', fontWeight:700, marginBottom:7 }}>📋 Instructions</div>
                  <p style={{ fontSize:'0.83rem', color:'#475569', lineHeight:1.7 }}>
                    {recipe.instructions}
                  </p>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}