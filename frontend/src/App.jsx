import React, { useEffect, useMemo, useState } from 'react'
import { Search, Heart, CarFront, Sparkles, History, LogOut, UserRound, SlidersHorizontal, MapPin, Gauge, Fuel, Settings2, ArrowUpRight, Menu, X, RefreshCw } from 'lucide-react'

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
const money = value => new Intl.NumberFormat('en-US').format(value || 0) + ' ₸'

function App() {
  const [token, setToken] = useState(localStorage.getItem('automarket_token') || '')
  const [user, setUser] = useState(null)
  const [authMode, setAuthMode] = useState('login')
  const [auth, setAuth] = useState({name:'',email:'',password:''})
  const [page, setPage] = useState('catalog')
  const [cars, setCars] = useState([])
  const [recommendations, setRecommendations] = useState([])
  const [history, setHistory] = useState([])
  const [favorites, setFavorites] = useState(new Set())
  const [filters, setFilters] = useState({q:'',condition:'',brand:''})
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')
  const [selected, setSelected] = useState(null)
  const [mobileOpen, setMobileOpen] = useState(false)

  async function request(path, options={}) {
    const response = await fetch(API + path, {
      ...options,
      headers: {'Content-Type':'application/json', ...(token ? {Authorization:`Bearer ${token}`} : {}), ...(options.headers || {})}
    })
    if (!response.ok) {
      const body = await response.text()
      throw new Error(body || `Request failed (${response.status})`)
    }
    if (response.status === 204) return null
    return response.json()
  }

  async function loadCatalog() {
    setLoading(true)
    try {
      const params = new URLSearchParams()
      if (filters.q) params.set('q', filters.q)
      if (filters.brand) params.set('brand', filters.brand)
      if (filters.condition) params.set('condition', filters.condition)
      const data = await request('/cars' + (params.size ? `?${params}` : ''))
      setCars(data)
    } catch(e) { setMessage(e.message) } finally { setLoading(false) }
  }
  async function loadPersonal() {
    if (!token) return
    try {
      const [me, events, recs] = await Promise.all([
        request('/auth/me'), request('/interactions/history'), request('/recommendations')
      ])
      setUser(me)
      setHistory(events)
      setRecommendations(recs)
      setFavorites(new Set(events.filter(x=>x.type==='FAVORITE').map(x=>x.carId)))
    } catch(e) { if (String(e.message).includes('401') || String(e.message).includes('403')) logout(); else setMessage(e.message) }
  }
  useEffect(() => { loadCatalog() }, [filters.q, filters.brand, filters.condition])
  useEffect(() => { if (token) loadPersonal(); else setUser(null) }, [token])
  useEffect(() => { if (!message) return; const t=setTimeout(()=>setMessage(''),4500); return ()=>clearTimeout(t) }, [message])

  async function submitAuth(e) {
    e.preventDefault()
    try {
      const path = authMode==='login' ? '/auth/login' : '/auth/register'
      const payload = authMode==='login' ? {email:auth.email,password:auth.password} : auth
      const data = await request(path,{method:'POST',body:JSON.stringify(payload)})
      localStorage.setItem('automarket_token',data.token); setToken(data.token); setMessage('Welcome to AutoMarket')
    } catch(e) { setMessage(e.message) }
  }
  function logout() { localStorage.removeItem('automarket_token'); setToken(''); setUser(null); setPage('catalog'); setFavorites(new Set()) }

  async function interact(carId,type) {
    if (!token) { setMessage('Sign in to save favorites and build recommendations.'); return }
    try {
      await request('/interactions',{method:'POST',body:JSON.stringify({carId,type})})
      if (type==='FAVORITE') setFavorites(old=>new Set([...old,carId]))
      await loadPersonal()
      setMessage(type==='FAVORITE'?'Added to favorites':'View recorded')
    } catch(e) { setMessage(e.message) }
  }
  async function removeFavorite(carId) {
    try { await request(`/interactions/favorites/${carId}`,{method:'DELETE'}); await loadPersonal(); setMessage('Removed from favorites') }
    catch(e) { setMessage(e.message) }
  }
  async function openCar(car) {
    setSelected(car)
    if (token) { try { await request('/interactions',{method:'POST',body:JSON.stringify({carId:car.id,type:'VIEW'})}); await loadPersonal() } catch(e) { setMessage(e.message) } }
  }

  const favoriteCars = useMemo(()=>cars.filter(c=>favorites.has(c.id)),[cars,favorites])
  const historyCars = useMemo(()=>history.filter(x=>x.type==='VIEW').map(x=>({event:x,car:cars.find(c=>c.id===x.carId)})).filter(x=>x.car),[history,cars])
  const title = page==='catalog'?'Explore cars':page==='recommendations'?'Picked for you':page==='favorites'?'Your favorites':'Recently viewed'
  const nav = [
    {id:'catalog',label:'Explore',icon:CarFront},
    {id:'recommendations',label:'For you',icon:Sparkles,auth:true},
    {id:'favorites',label:'Favorites',icon:Heart,auth:true},
    {id:'history',label:'Recently viewed',icon:History,auth:true}
  ]

  if (!token) return <div className="auth-shell">
    <div className="auth-visual"><div className="brand"><span className="brand-mark"><CarFront size={20}/></span> automarket</div><div className="auth-copy"><span className="eyebrow">THE ROAD STARTS HERE</span><h1>Find a car that<br/><em>moves you.</em></h1><p>Explore trusted listings and discover vehicles matched to your interests.</p><div className="visual-stats"><div><b>Curated</b><span>vehicle listings</span></div><div><b>Personal</b><span>recommendations</span></div></div></div><div className="visual-car"><div className="car-glow"></div><CarFront size={190} strokeWidth={0.65}/></div><span className="auth-foot">AUTOMARKET · YOUR NEXT CHAPTER</span></div>
    <div className="auth-panel"><div className="auth-card"><div className="mobile-brand brand"><span className="brand-mark"><CarFront size={20}/></span> automarket</div><span className="eyebrow">WELCOME {authMode==='login'?'BACK':'ABOARD'}</span><h2>{authMode==='login'?'Sign in to continue':'Create your account'}</h2><p className="muted">Your next car is closer than you think.</p><form onSubmit={submitAuth}>{authMode==='register'&&<label>Full name<input required value={auth.name} onChange={e=>setAuth({...auth,name:e.target.value})} placeholder="Alex Morgan"/></label>}<label>Email address<input required type="email" value={auth.email} onChange={e=>setAuth({...auth,email:e.target.value})} placeholder="you@example.com"/></label><label>Password<input required minLength="6" type="password" value={auth.password} onChange={e=>setAuth({...auth,password:e.target.value})} placeholder="At least 6 characters"/></label><button className="primary full">{authMode==='login'?'Sign in':'Create account'} <ArrowUpRight size={17}/></button></form><p className="switch-auth">{authMode==='login'?"New to AutoMarket?":"Already have an account?"} <button onClick={()=>setAuthMode(authMode==='login'?'register':'login')}>{authMode==='login'?'Create account':'Sign in'}</button></p></div></div>
    {message&&<div className="toast">{message}</div>}
  </div>

  return <div className="app-shell">
    <aside className={`sidebar ${mobileOpen?'open':''}`}><div className="brand"><span className="brand-mark"><CarFront size={20}/></span> automarket <button className="mobile-close" onClick={()=>setMobileOpen(false)}><X/></button></div><div className="side-label">DISCOVER</div><nav>{nav.map(item=>{const Icon=item.icon;return <button key={item.id} className={`nav-item ${page===item.id?'active':''}`} onClick={()=>{setPage(item.id);setMobileOpen(false)}}><Icon size={18}/>{item.label}{item.id==='favorites'&&favorites.size>0&&<span className="nav-count">{favorites.size}</span>}</button>})}</nav><div className="sidebar-bottom"><div className="profile-mini"><div className="avatar">{(user?.name||'U').slice(0,1).toUpperCase()}</div><div><b>{user?.name||'Driver'}</b><span>{user?.email||'Signed in'}</span></div></div><button className="nav-item logout" onClick={logout}><LogOut size={17}/> Sign out</button></div></aside>
    <main className="main"><header className="topbar"><button className="menu-btn" onClick={()=>setMobileOpen(true)}><Menu/></button><div className="crumb">Marketplace <span>/</span> <b>{title}</b></div><div className="top-actions"><span className="online-dot"></span><span className="top-user">{user?.name}</span><div className="avatar small">{(user?.name||'U').slice(0,1).toUpperCase()}</div></div></header>
      <section className="content"><div className="page-heading"><div><span className="eyebrow">{page==='recommendations'?'SMART MATCHES':'AUTOMARKET MARKETPLACE'}</span><h1>{title}<span className="heading-period">.</span></h1><p>{page==='recommendations'?'Recommendations shaped by your activity and similar users.':page==='catalog'?'Browse the latest listings and find your perfect match.':page==='favorites'?'The vehicles you have saved for later.':'Cars you have recently explored.'}</p></div><button className="icon-button" onClick={()=>{loadCatalog();loadPersonal()}} title="Refresh"><RefreshCw size={18}/></button></div>
        {page==='catalog'&&<div className="filter-bar"><div className="searchbox"><Search size={18}/><input placeholder="Search make, model or keyword..." value={filters.q} onChange={e=>setFilters({...filters,q:e.target.value})}/></div><div className="filter-select"><SlidersHorizontal size={16}/><select value={filters.condition} onChange={e=>setFilters({...filters,condition:e.target.value})}><option value="">All conditions</option><option value="NEW">New</option><option value="USED">Used</option></select></div><div className="filter-select"><select value={filters.brand} onChange={e=>setFilters({...filters,brand:e.target.value})}><option value="">All brands</option>{[...new Set(cars.map(c=>c.brand))].sort().map(b=><option key={b}>{b}</option>)}</select></div></div>}
        {page==='recommendations'&&<div className="recommend-banner"><div className="banner-icon"><Sparkles/></div><div><b>Powered by collaborative filtering</b><span>Discover cars liked or viewed by people with similar interests.</span></div><span className="algo-tag">ITEM SIGNALS · USER SIMILARITY</span></div>}
        {loading?<div className="loading">Loading marketplace...</div>:<div className="car-grid">
          {(page==='catalog'?cars:page==='recommendations'?recommendations.map(x=>({...x.car,recommendation:x})):page==='favorites'?favoriteCars:historyCars.map(x=>x.car)).map(car=><article className="car-card" key={car.id}><div className="car-image" onClick={()=>openCar(car)}><div className="car-image-label">{car.condition==='NEW'?'BRAND NEW':'PRE-OWNED'}</div><div className="car-art">{car.imageUrls?.[0] ? <><img src={car.imageUrls[0]} alt={`${car.brand} ${car.model}`} onError={e=>{e.currentTarget.style.display='none';e.currentTarget.nextElementSibling.style.display='block'}}/><CarFront className="photo-fallback" size={100} strokeWidth={0.75}/></> : <CarFront size={100} strokeWidth={0.75}/>}</div><button className={`heart-btn ${favorites.has(car.id)?'saved':''}`} onClick={e=>{e.stopPropagation();favorites.has(car.id)?removeFavorite(car.id):interact(car.id,'FAVORITE')}}><Heart size={18} fill={favorites.has(car.id)?'currentColor':'none'}/></button><span className="image-year">{car.year}</span></div><div className="car-info"><div className="car-title-row"><div><span className="car-brand">{car.brand}</span><h3>{car.model}</h3></div><span className="condition-pill">{car.condition}</span></div><div className="car-specs"><span><Gauge size={14}/>{(car.mileage||0).toLocaleString()} km</span><span><Fuel size={14}/>{car.fuelType||'—'}</span><span><Settings2 size={14}/>{car.transmission||'—'}</span></div><div className="car-footer"><div><b>{money(car.price)}</b><span><MapPin size={12}/>{car.location||'Kazakhstan'}</span></div><button className="view-btn" onClick={()=>openCar(car)}>View <ArrowUpRight size={15}/></button></div>{car.recommendation&&<div className="rec-reason"><Sparkles size={13}/>{car.recommendation.reason}</div>}</div></article>)}
        </div>}
        {!loading&&((page==='catalog'&&cars.length===0)||(page==='recommendations'&&recommendations.length===0)||(page==='favorites'&&favoriteCars.length===0)||(page==='history'&&historyCars.length===0))&&<div className="empty"><div className="empty-icon"><CarFront/></div><h3>Nothing to show just yet</h3><p>{page==='recommendations'?'Explore cars and save or view a few listings to personalize your recommendations.':'Try another filter or explore the catalogue to get started.'}</p><button className="primary" onClick={()=>setPage('catalog')}>Explore cars <ArrowUpRight size={16}/></button></div>}
        <footer className="footer"><span>© 2026 AutoMarket</span><span>Find your next drive.</span></footer></section>
    </main>
    {selected&&<div className="modal-backdrop" onClick={()=>setSelected(null)}><div className="detail-modal" onClick={e=>e.stopPropagation()}><button className="modal-close" onClick={()=>setSelected(null)}><X/></button><div className="detail-art">{selected.imageUrls?.[0] ? <><img src={selected.imageUrls[0]} alt={`${selected.brand} ${selected.model}`} onError={e=>{e.currentTarget.style.display='none';e.currentTarget.nextElementSibling.style.display='block'}}/><CarFront className="photo-fallback" size={150} strokeWidth={0.7}/></> : <CarFront size={150} strokeWidth={0.7}/>}</div><span className="eyebrow">{selected.condition} VEHICLE</span><h2>{selected.brand} {selected.model}</h2><div className="detail-price">{money(selected.price)}</div><p>{selected.description||'A great vehicle, ready for its next owner.'}</p><div className="detail-grid">{[['Year',selected.year],['Mileage',`${(selected.mileage||0).toLocaleString()} km`],['Fuel',selected.fuelType],['Transmission',selected.transmission],['Body type',selected.bodyType],['Location',selected.location]].map(([k,v])=><div key={k}><span>{k}</span><b>{v||'—'}</b></div>)}</div><button className="primary full" onClick={()=>favorites.has(selected.id)?removeFavorite(selected.id):interact(selected.id,'FAVORITE')}><Heart size={17}/> {favorites.has(selected.id)?'Saved to favorites':'Add to favorites'}</button></div></div>}
    {message&&<div className="toast">{message}</div>}
  </div>
}
export default App
