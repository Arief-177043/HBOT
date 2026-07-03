import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Suspense, lazy } from 'react';
import { CircularProgress, Box } from '@mui/material';
import { AuthProvider, useAuth } from './context/AuthContext';
import { AppThemeProvider } from './context/ThemeContext';
import ErrorBoundary from './components/common/ErrorBoundary';
import LoginPage from './pages/LoginPage';

const MainLayout = lazy(() => import('./components/layout/MainLayout'));
const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const HospitalLayoutPage = lazy(() => import('./pages/HospitalLayoutPage'));
const BedsPage = lazy(() => import('./pages/BedsPage'));
const PatientsPage = lazy(() => import('./pages/PatientsPage'));
const AdmissionsPage = lazy(() => import('./pages/AdmissionsPage'));
const WaitingQueuePage = lazy(() => import('./pages/WaitingQueuePage'));
const ReservationsPage = lazy(() => import('./pages/ReservationsPage'));
const CleaningPage = lazy(() => import('./pages/CleaningPage'));
const MaintenancePage = lazy(() => import('./pages/MaintenancePage'));
const AnalyticsPage = lazy(() => import('./pages/AnalyticsPage'));
const SearchPage = lazy(() => import('./pages/SearchPage'));
const ProfilePage = lazy(() => import('./pages/ProfilePage'));

function PageLoader() {
  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '50vh' }}>
      <CircularProgress />
    </Box>
  );
}

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, staleTime: 10000 } },
});

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? <>{children}</> : <Navigate to="/login" replace />;
}

function AppRoutes() {
  return (
    <Suspense fallback={<PageLoader />}>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/" element={<PrivateRoute><MainLayout /></PrivateRoute>}>
          <Route index element={<DashboardPage />} />
          <Route path="layout" element={<HospitalLayoutPage />} />
          <Route path="beds" element={<BedsPage />} />
          <Route path="patients" element={<PatientsPage />} />
          <Route path="admissions" element={<AdmissionsPage />} />
          <Route path="queue" element={<WaitingQueuePage />} />
          <Route path="reservations" element={<ReservationsPage />} />
          <Route path="cleaning" element={<CleaningPage />} />
          <Route path="maintenance" element={<MaintenancePage />} />
          <Route path="analytics" element={<AnalyticsPage />} />
          <Route path="search" element={<SearchPage />} />
          <Route path="profile" element={<ProfilePage />} />
        </Route>
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </Suspense>
  );
}

export default function App() {
  return (
    <ErrorBoundary>
      <QueryClientProvider client={queryClient}>
        <AppThemeProvider>
          <AuthProvider>
            <BrowserRouter>
              <AppRoutes />
            </BrowserRouter>
          </AuthProvider>
        </AppThemeProvider>
      </QueryClientProvider>
    </ErrorBoundary>
  );
}
