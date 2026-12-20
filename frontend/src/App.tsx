import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router';
import { FollowUpCountProvider } from './components/FollowUpCount';
import { Layout } from './components/Layout';
import { ApplicationDetailPage } from './pages/applications/ApplicationDetailPage';
import { ApplicationFormPage } from './pages/applications/ApplicationFormPage';
import { ApplicationListPage } from './pages/applications/ApplicationListPage';
import { CompanyDetailPage } from './pages/companies/CompanyDetailPage';
import { CompanyFormPage } from './pages/companies/CompanyFormPage';
import { CompanyListPage } from './pages/companies/CompanyListPage';
import { FollowUpsPage } from './pages/follow-ups/FollowUpsPage';
import { NotFoundPage } from './pages/NotFoundPage';
import { Loading } from './components/States';

// Recharts is only needed on the statistics page: load it on demand.
const StatsPage = lazy(() => import('./pages/stats/StatsPage').then((m) => ({ default: m.StatsPage })));

export function App() {
  return (
    <FollowUpCountProvider>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Navigate to="/applications" replace />} />
          <Route path="applications" element={<ApplicationListPage />} />
          <Route path="applications/new" element={<ApplicationFormPage />} />
          <Route path="applications/:id" element={<ApplicationDetailPage />} />
          <Route path="applications/:id/edit" element={<ApplicationFormPage />} />
          <Route path="companies" element={<CompanyListPage />} />
          <Route path="companies/new" element={<CompanyFormPage />} />
          <Route path="companies/:id" element={<CompanyDetailPage />} />
          <Route path="companies/:id/edit" element={<CompanyFormPage />} />
          <Route path="follow-ups" element={<FollowUpsPage />} />
          <Route
            path="stats"
            element={
              <Suspense fallback={<Loading />}>
                <StatsPage />
              </Suspense>
            }
          />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
      </Routes>
    </FollowUpCountProvider>
  );
}
