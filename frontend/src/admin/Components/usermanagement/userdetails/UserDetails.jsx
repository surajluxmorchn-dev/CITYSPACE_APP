import { useState } from 'react'
import { Navigate } from '../UserManagementRouter.jsx'
import { useNavigate, useOutletContext, useParams } from '../UserManagementRouterContext.js'
import './userdetails.css'

function ProfileSummary({ user, onStatusChange, onDelete }) {
  const initials = user.name
    .split(' ')
    .map((part) => part[0])
    .join('')

  return (
    <>
      <section className="details-profile">
        <div className="details-person">
          <div className="details-avatar" aria-hidden="true">{initials}</div>
          <div className="details-identity">
            <div className="details-name-row">
              <h2>{user.name}</h2>
              <span className="role-badge">Customer</span>
              <span className={`details-status details-status--${user.status.toLowerCase()}`}>{user.status}</span>
            </div>
            <div className="details-contact">
              <p>{user.email}</p>
              <span aria-hidden="true">·</span>
              <p>{user.mobile}</p>
            </div>
          </div>
        </div>
        <div className="details-actions">
          <button
            className={`pill-button ${user.status === 'Blocked' ? 'pill-button--green' : 'pill-button--red'}`}
            onClick={onStatusChange}
            type="button"
          >
            {user.status === 'Blocked' ? 'Unblock User' : 'Block User'}
          </button>
          <button className="pill-button pill-button--pink" onClick={onDelete} type="button">Delete User</button>
        </div>
      </section>
      <section className="details-meta" aria-label="User account overview">
        <div className="meta-card">
          <span className="meta-icon" aria-hidden="true">▦</span>
          <span><b>Registration Date</b><small>{user.joined}</small></span>
        </div>
        <div className="meta-card">
          <span className="meta-icon" aria-hidden="true">⌖</span>
          <span><b>Location</b><small>{user.location}</small></span>
        </div>
      </section>
    </>
  )
}

function InfoRows({ user }) {
  const userInfo = [
    ['User ID', user.id],
    ['Full Name', user.name],
    ['Email Address', user.email],
    ['Phone Number', user.mobile],
    ['Role', 'Customer'],
    ['Account Status', user.status],
    ['Register Date', user.joined],
    ['Location', user.location],
  ]

  return (
    <section className="personal-info">
      <h2>Personal Information</h2>
      <dl>
        {userInfo.map(([label, value]) => (
          <div className="info-row" key={label}>
            <dt>{label}</dt>
            <dd className={label === 'Account Status' ? `info-status info-status--${user.status.toLowerCase()}` : ''}>
              {value}
            </dd>
          </div>
        ))}
      </dl>
    </section>
  )
}

function UserDetails() {
  const { userId } = useParams()
  const navigate = useNavigate()
  const { data, updateUser, deleteUser, addActivity } = useOutletContext()
  const user = data.users.find((item) => item.id === userId)
  const [message, setMessage] = useState('')
  const [errorMessage, setErrorMessage] = useState('')
  const userBookings = data.bookings.filter((booking) => booking.userId === userId)
  const userPayments = data.payments.filter((payment) => payment.userId === userId)

  if (!user) {
    return <Navigate to="/users" replace />
  }

  const changeStatus = async () => {
    const blocking = user.status !== 'Blocked'
    const nextStatus = blocking ? 'Blocked' : 'Active'
    const action = blocking ? 'block' : 'unblock'
    if (!window.confirm(`Are you sure you want to ${action} ${user.name}'s account?`)) {
      return
    }

    setErrorMessage('')
    try {
      await updateUser(user.id, { status: nextStatus })
      setMessage(`Account ${action}ed successfully.`)
      try {
        await addActivity({
          userId: user.id,
          type: 'Account Blocked / Unblocked',
          description: `Account was ${action}ed by an administrator.`,
        })
      } catch (error) {
        setErrorMessage(`Account status was updated, but its activity could not be recorded: ${error.message}`)
      }
    } catch (error) {
      setErrorMessage(error.response?.data?.message || error.message || 'Could not update account status.')
    }
  }

  const handleDeleteUser = async () => {
    if (!window.confirm(`Permanently delete ${user.name}? This action cannot be undone.`)) {
      return
    }

    setErrorMessage('')
    try {
      await deleteUser(user.id)
      navigate('/users')
    } catch (error) {
      setErrorMessage(error.response?.data?.message || error.message || 'Could not delete user.')
    }
  }

  return (
    <main className="details-page">
      <button
        className="history-back-button"
        onClick={() => navigate('/users')}
        type="button"
      >
        Back to User List
      </button>
      <header className="details-heading">
        <h1 className="page-heading">User Details</h1>
        <p className="page-subtitle">View and manage the details of the selected user</p>
      </header>
      <ProfileSummary
        user={user}
        onStatusChange={changeStatus}
        onDelete={handleDeleteUser}
      />
      <nav className="details-history-actions" aria-label="User history">
        <button
          className="pill-button pill-button--purple"
          onClick={() => navigate(`/users/details/${user.id}/bookings`)}
          type="button"
        >
          Booking History
        </button>
        <button
          className="pill-button pill-button--purple"
          onClick={() => navigate(`/users/details/${user.id}/payments`)}
          type="button"
        >
          Payment History
        </button>
      </nav>
      {message && <p className="details-message" role="status">{message}</p>}
      {errorMessage && <p className="details-message" role="alert">{errorMessage}</p>}
      <div className="details-tab-content">
        <div className="user-information-content">
          <section className="account-summary" aria-label="User account summary">
            <article className="account-summary-card">
              <span>Bookings</span>
              <strong>{userBookings.length}</strong>
              <small>{userBookings.filter((booking) => ['Complete', 'Completed'].includes(booking.status)).length} completed</small>
            </article>
            <article className="account-summary-card">
              <span>Successful payments</span>
              <strong>{userPayments.filter((payment) => payment.status === 'Success').length}</strong>
              <small>{userPayments.length} total transactions</small>
            </article>
          </section>
          <InfoRows user={user} />
        </div>
      </div>
    </main>
  )
}

export default UserDetails
