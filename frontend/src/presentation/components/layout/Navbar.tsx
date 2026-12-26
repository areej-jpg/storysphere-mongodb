import { NavLink } from 'react-router-dom';
import { useState } from 'react';
import { ThemeToggle } from '@presentation/components/ui/ThemeToggle';

const links = [
  { to: '/#features', label: 'Features' },
  { to: '/#about', label: 'About' },
];

export function Navbar() {
  const [open, setOpen] = useState(false);

  return (
    <header className="animate-fade-in absolute inset-x-0 top-0 z-20">
      <nav
        className="mx-auto flex max-w-6xl items-center justify-between px-5 py-4 md:px-8"
        aria-label="Primary"
      >
        <NavLink
          to="/"
          className="font-display text-xl font-semibold tracking-tight text-[#e8eef1] md:text-2xl"
          onClick={() => setOpen(false)}
        >
          StorySphere
        </NavLink>

        <div className="flex items-center gap-2 md:hidden">
          <ThemeToggle lightOnDark />
          <button
            type="button"
            className="inline-flex items-center justify-center rounded-md p-2 text-[#e8eef1]"
            aria-expanded={open}
            aria-controls="mobile-nav"
            onClick={() => setOpen((value) => !value)}
          >
            <span className="sr-only">Toggle menu</span>
            <span className="relative block h-4 w-6" aria-hidden="true">
              <span
                className={`absolute left-0 top-0 h-0.5 w-full bg-current transition ${open ? 'top-1.5 rotate-45' : ''}`}
              />
              <span
                className={`absolute left-0 top-1.5 h-0.5 w-full bg-current transition ${open ? 'opacity-0' : ''}`}
              />
              <span
                className={`absolute left-0 top-3 h-0.5 w-full bg-current transition ${open ? 'top-1.5 -rotate-45' : ''}`}
              />
            </span>
          </button>
        </div>

        <div className="hidden items-center gap-6 md:flex">
          {links.map((link) => (
            <a
              key={link.to}
              href={link.to}
              className="text-sm font-medium text-[#e8eef1]/80 transition hover:text-[#e8eef1]"
            >
              {link.label}
            </a>
          ))}
          <ThemeToggle lightOnDark />
          <NavLink
            to="/dashboard"
            className="text-sm font-medium text-[#e8eef1]/80 transition hover:text-[#e8eef1]"
          >
            Dashboard
          </NavLink>
          <NavLink
            to="/login"
            className="text-sm font-medium text-[#e8eef1]/80 transition hover:text-[#e8eef1]"
          >
            Log in
          </NavLink>
          <NavLink
            to="/register"
            className="hover-lift border border-[#e8eef1]/40 px-4 py-2 text-sm font-semibold text-[#e8eef1] transition hover:border-[#e8eef1] hover:bg-[#e8eef1]/10"
          >
            Sign up
          </NavLink>
        </div>
      </nav>

      {open ? (
        <div
          id="mobile-nav"
          className="glass-strong border-t border-white/10 px-5 py-4 md:hidden"
        >
          <div className="flex flex-col gap-4">
            {links.map((link) => (
              <a
                key={link.to}
                href={link.to}
                className="text-base font-medium text-[#e8eef1]"
                onClick={() => setOpen(false)}
              >
                {link.label}
              </a>
            ))}
            <NavLink
              to="/dashboard"
              className="text-base font-medium text-[#e8eef1]"
              onClick={() => setOpen(false)}
            >
              Dashboard
            </NavLink>
            <NavLink
              to="/login"
              className="text-base font-medium text-[#e8eef1]"
              onClick={() => setOpen(false)}
            >
              Log in
            </NavLink>
            <NavLink
              to="/register"
              className="text-base font-semibold text-sand"
              onClick={() => setOpen(false)}
            >
              Sign up
            </NavLink>
          </div>
        </div>
      ) : null}
    </header>
  );
}
