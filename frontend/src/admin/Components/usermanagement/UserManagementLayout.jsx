import { useEffect, useState } from 'react'
import initialData from './data.json'
import BookingHistory from './bookinghistory/BookingHistory.jsx'
import PaymentHistory from './paymenthistory/PaymentHistory.jsx'
import UserDetails from './userdetails/UserDetails.jsx'
import UserList from './userlist/userlist.jsx'
import { Outlet, UserManagementRouterProvider } from './UserManagementRouter.jsx'
import './usermanagement.css'

function UserManagementLayout() {
  const [pathname, setPathname] = useState(() => window.location.pathname)
  const [data, setData] = useState(() => structuredClone(initialData))

  useEffect(() => {
    const updatePathname = () => setPathname(window.location.pathname)
    window.addEventListener('popstate', updatePathname)
    return () => window.removeEventListener('popstate', updatePathname)
  }, [])

  const navigate = (to, { replace = false } = {}) => {
    window.history[replace ? 'replaceState' : 'pushState']({}, '', to)
    window.dispatchEvent(new PopStateEvent('popstate'))
  }

  const updateUser = async (userId, changes) => {
    setData((current) => ({
      ...current,
      users: current.users.map((user) => user.id === userId
        ? { ...user, ...changes }
        : user),
    }))
  }

  const deleteUser = async (userId) => {
    setData((current) => ({
      ...current,
      users: current.users.filter((user) => user.id !== userId),
    }))
  }

  const addActivity = async (activity) => {
    setData((current) => ({
      ...current,
      activities: [{
        ...activity,
        id: `ACT-${Date.now()}`,
        timestamp: new Date().toISOString(),
      }, ...current.activities],
    }))
  }

  const detailMatch = pathname.match(/^\/users\/details\/([^/]+)(?:\/(bookings|payments))?\/?$/)
  const params = detailMatch ? { userId: decodeURIComponent(detailMatch[1]) } : {}
  const screen = pathname === '/users'
    ? <UserList />
    : detailMatch?.[2] === 'bookings'
      ? <BookingHistory />
      : detailMatch?.[2] === 'payments'
        ? <PaymentHistory />
        : detailMatch
          ? <UserDetails />
          : <UserList />
  const navigateFromRouter = (to, options) => navigate(to, options)

  return (
    <UserManagementRouterProvider
      value={{ pathname, navigate: navigateFromRouter, params, outletContext: null }}
    >
      <div className="admin-shell">
        <div className="admin-main">
          <div className="admin-page-content">
            <Outlet context={{ data, updateUser, deleteUser, addActivity }}>
              {screen}
            </Outlet>
          </div>
        </div>
      </div>
    </UserManagementRouterProvider>
  )
}

export default UserManagementLayout
