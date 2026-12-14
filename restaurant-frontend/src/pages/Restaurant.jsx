import { useEffect, useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import api from '../api/axios'

export default function Restaurant() {
  const [restaurants, setRestaurants] = useState([])
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    async function init() {
      try {
        const me = await api.get('/api/auth/me')
        setUser(me.data)
        const res = await api.get('/api/restaurants')
        setRestaurants(res.data.content || [])
      } catch (error) {
        console.error(error)
        navigate('/login')
      } finally {
        setLoading(false)
      }
    }
    init()
  }, [navigate])

  async function handleLogout() {
    try {
      await api.post('/api/auth/logout')
    } catch (_) {}
    navigate('/login')
  }

  if (loading) {
    return <div style={{ padding: '2rem' }}>Loading...</div>
  }

  const isAdmin = user?.role === 'ROLE_ADMIN'

  return (
    <div style={{ padding: '2rem' }}>
      <h1>Restaurant List</h1>
      <p>Welcome, <strong>{user?.username}</strong> ({user?.role})</p>
      <button onClick={handleLogout} style={{ marginBottom: '1rem', marginRight: '0.5rem' }}>
        Logout
      </button>
      {isAdmin && (
        <Link to="/restaurant/add" style={{ marginLeft: '0.5rem' }}>Add Restaurant</Link>
      )}
      <table border="1" cellPadding="8" style={{ marginTop: '1rem', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#eee' }}>
            <th>Name</th>
            <th>Rating</th>
            <th>Location</th>
          </tr>
        </thead>
        <tbody>
          {restaurants.map((r, idx) => (
            <tr key={r.id || idx}>
              <td>{r.name}</td>
              <td>{r.rating}</td>
              <td>{r.location}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
