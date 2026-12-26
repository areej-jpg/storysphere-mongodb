import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { LandingPage } from '@presentation/pages/LandingPage';
import { LoginPage } from '@presentation/pages/LoginPage';
import { RegisterPage } from '@presentation/pages/RegisterPage';
import { DashboardPage } from '@presentation/pages/DashboardPage';
import { StorySpherePage } from '@presentation/pages/StorySpherePage';
import { GlobalSearchPage } from '@presentation/pages/GlobalSearchPage';
import { DiscoverPage } from '@presentation/pages/DiscoverPage';
import { LibraryPage } from '@presentation/pages/LibraryPage';
import { SettingsPage } from '@presentation/pages/SettingsPage';
import { TasteMatchPage } from '@presentation/pages/TasteMatchPage';
import { BookDetailPage } from '@presentation/pages/BookDetailPage';
import { MovieDetailPage } from '@presentation/pages/MovieDetailPage';
import { ProfilePage } from '@presentation/pages/ProfilePage';
import { WatchPartiesPage } from '@presentation/pages/WatchPartiesPage';
import { DashboardLayout } from '@presentation/layout/DashboardLayout';
import { RequireAuth } from '@presentation/components/auth/RequireAuth';

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route path="/sphere" element={<RequireAuth><StorySpherePage /></RequireAuth>} />

        <Route path="/dashboard" element={<DashboardLayout />}>
          <Route index element={<DashboardPage />} />
          <Route path="search" element={<GlobalSearchPage />} />
          <Route path="discover" element={<DiscoverPage />} />
          <Route path="books/:id" element={<BookDetailPage />} />
          <Route path="movies/:id" element={<MovieDetailPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="watch-parties" element={<WatchPartiesPage />} />
          <Route path="users/:userId/match" element={<RequireAuth><TasteMatchPage /></RequireAuth>} />
          <Route path="users/:userId" element={<ProfilePage />} />
          <Route path="library" element={<RequireAuth><LibraryPage /></RequireAuth>} />
          <Route path="sphere" element={<Navigate to="/sphere" replace />} />
          <Route path="settings" element={<RequireAuth><SettingsPage /></RequireAuth>} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
