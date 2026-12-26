import { NavLink } from 'react-router-dom';
import { useState } from 'react';
import { GlobalSearchBar } from '@presentation/components/search/GlobalSearchBar';
import { currentDisplayName } from '@infrastructure/auth/session';
import { ThemeToggle } from '@presentation/components/ui/ThemeToggle';

type DashboardNavbarProps = {
  onMenuClick: () => void;
};

export function DashboardNavbar({ onMenuClick }: DashboardNavbarProps) {
  const [mobileSearchOpen, setMobileSearchOpen] = useState(false);
  const displayName = currentDisplayName();
  const initial = (displayName || 'A').charAt(0).toUpperCase();

  return (
    <header className="sticky top-0 z-30 border-b border-ink/8 glass">
      <div className="mx-auto flex h-16 max-w-[1400px] items-center gap-4 px-4 sm:px-6 lg:px-8">
        <button
          type="button"
          className="inline-flex p-2 text-ink/70 transition hover:text-ink lg:hidden"
          aria-label="Open sidebar"
          onClick={onMenuClick}
        >
          <MenuIcon />
        </button>

        <NavLink
          to="/dashboard"
          className="font-display text-xl font-semibold tracking-tight text-ink lg:hidden"
        >
          StorySphere
        </NavLink>

        <NavLink
          to="/dashboard"
          className="hidden font-display text-xl font-semibold tracking-tight text-ink lg:inline"
        >
          StorySphere
        </NavLink>

        <div className="mx-4 hidden min-w-0 flex-1 justify-center md:flex">
          <GlobalSearchBar compact className="w-full max-w-md" />
        </div>

        <div className="ml-auto flex items-center gap-2 sm:gap-3 md:ml-0">
          <button
            type="button"
            className="p-2 text-ink/60 transition hover:text-ink md:hidden"
            aria-label="Open search"
            aria-expanded={mobileSearchOpen}
            onClick={() => setMobileSearchOpen((open) => !open)}
          >
            <SearchIcon />
          </button>
          <ThemeToggle />
          <NavLink
            to="/dashboard/profile"
            className="hover-lift flex h-9 w-9 items-center justify-center rounded-full bg-teal text-sm font-semibold text-mist transition hover:bg-teal-deep"
            title={displayName ? `${displayName}'s profile` : 'Your profile'}
            aria-label="Open your profile"
          >
            {initial}
          </NavLink>
        </div>
      </div>

      {mobileSearchOpen ? (
        <div className="border-t border-ink/8 px-4 py-3 md:hidden">
          <GlobalSearchBar
            autoFocus
            onSubmitExtra={() => setMobileSearchOpen(false)}
          />
        </div>
      ) : null}
    </header>
  );
}

function MenuIcon() {
  return (
    <svg width="22" height="22" viewBox="0 0 22 22" fill="none" aria-hidden="true">
      <path d="M4 7h14M4 11h14M4 15h14" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
    </svg>
  );
}

function SearchIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 16 16" fill="none" aria-hidden="true">
      <circle cx="7" cy="7" r="4.5" stroke="currentColor" strokeWidth="1.4" />
      <path d="M10.5 10.5L14 14" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" />
    </svg>
  );
}
