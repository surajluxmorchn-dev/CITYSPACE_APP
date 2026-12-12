import { Navigate, Route, Routes } from 'react-router-dom'
import AuthApp from '../vendor/Components/Auth/AuthApp/AuthApp'
import OnboardingApp from '../vendor/Components/onboarding/OnboardingApp'
import VendorCategoryDashboard from '../vendor/Components/DashBoard/VendorCategoryDashboard/VendorCategoryDashboard'
import ProfileStep from '../vendor/Components/registration/ProfileStep'

function AuthGuard({ children }) {
  const isAuthenticated = (() => {
    try {
      return (
        sessionStorage.getItem('cityspaceVendorAuthenticated') === 'true' ||
        localStorage.getItem('cityspaceVendorAuthenticated') === 'true'
      );
    } catch {
      return false;
    }
  })();
  if (!isAuthenticated) return <Navigate to="/vendor/signin" replace />;
  return children;
}

function VendorRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/vendor/signin" replace />} />
      <Route path="/signin/*" element={<AuthApp initialMode="signin" />} />
      <Route path="/signup" element={<AuthApp initialMode="signup" />} />
      <Route path="/verify-otp" element={<AuthApp initialMode="otp" />} />
      <Route path="/vendor-onboarding/*" element={<OnboardingApp />} />
      <Route path="/registration" element={<ProfileStep />} />
      <Route path="/modules" element={<Navigate to="/vendor/dashboard/dining" replace />} />
      <Route path="/dashboard/*" element={<AuthGuard><VendorCategoryDashboard /></AuthGuard>} />
      <Route path="*" element={<Navigate to="/vendor/signin" replace />} />
    </Routes>
  )
}

export default VendorRoutes
