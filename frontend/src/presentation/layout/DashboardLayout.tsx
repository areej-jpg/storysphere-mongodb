import { NavLink, Outlet } from 'react-router-dom';
import { useState } from 'react';
import { DashboardSidebar } from '@presentation/components/dashboard/DashboardSidebar';
import { DashboardNavbar } from '@presentation/components/dashboard/DashboardNavbar';
import { PageTransition } from '@presentation/components/ui/PageTransition';

export function DashboardLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="min-h-[100svh] bg-paper text-ink transition-colors duration-300">
      <DashboardNavbar onMenuClick={() => setSidebarOpen(true)} />

      <div className="mx-auto flex max-w-[1400px]">
        <aside className="sticky top-16 hidden h-[calc(100svh-4rem)] w-56 shrink-0 border-r border-ink/8 lg:block">
          <DashboardSidebar />
        </aside>

        {sidebarOpen ? (
          <div className="fixed inset-0 z-40 lg:hidden" role="dialog" aria-modal="true">
            <button
              type="button"
              className="absolute inset-0 bg-void/50 backdrop-blur-sm"
              aria-label="Close menu"
              onClick={() => setSidebarOpen(false)}
            />
            <aside className="absolute inset-y-0 left-0 flex w-72 max-w-[85vw] flex-col glass-strong shadow-lg animate-fade-in">
              <div className="flex items-center justify-between border-b border-ink/8 px-5 py-4">
                <NavLink
                  to="/dashboard"
                  className="font-display text-xl font-semibold tracking-tight"
                  onClick={() => setSidebarOpen(false)}
                >
                  StorySphere
                </NavLink>
                <button
                  type="button"
                  className="p-2 text-ink/60 transition hover:text-ink"
                  aria-label="Close sidebar"
                  onClick={() => setSidebarOpen(false)}
                >
                  <CloseIcon />
                </button>
              </div>
              <DashboardSidebar onNavigate={() => setSidebarOpen(false)} />
            </aside>
          </div>
        ) : null}

        <main className="min-w-0 flex-1 px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
          <PageTransition>
            <Outlet />
          </PageTransition>
        </main>
      </div>
    </div>
  );
}

function CloseIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 20 20" fill="none" aria-hidden="true">
      <path d="M5 5l10 10M15 5L5 15" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
    </svg>
  );
}
