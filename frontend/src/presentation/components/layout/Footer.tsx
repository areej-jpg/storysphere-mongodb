import { NavLink } from 'react-router-dom';

export function Footer() {
  const year = new Date().getFullYear();

  return (
    <footer className="bg-void px-5 py-12 text-[#e8eef1] md:px-8">
      <div className="mx-auto flex max-w-6xl flex-col gap-10 md:flex-row md:items-start md:justify-between">
        <div>
          <p className="font-display text-2xl font-semibold tracking-tight">StorySphere</p>
          <p className="mt-3 max-w-xs text-sm leading-relaxed text-[#e8eef1]/65">
            A home for stories that travel from page to screen — led by the sphere.
          </p>
        </div>

        <div className="flex flex-wrap gap-10 text-sm">
          <div className="flex flex-col gap-3">
            <p className="font-semibold">Explore</p>
            <a href="/#features" className="text-[#e8eef1]/70 transition hover:text-[#e8eef1]">
              Features
            </a>
            <a href="/#about" className="text-[#e8eef1]/70 transition hover:text-[#e8eef1]">
              About
            </a>
            <NavLink to="/dashboard/discover" className="text-[#e8eef1]/70 transition hover:text-[#e8eef1]">
              Discover stories
            </NavLink>
          </div>
          <div className="flex flex-col gap-3">
            <p className="font-semibold">Account</p>
            <NavLink to="/login" className="text-[#e8eef1]/70 transition hover:text-[#e8eef1]">
              Log in
            </NavLink>
            <NavLink to="/register" className="text-[#e8eef1]/70 transition hover:text-[#e8eef1]">
              Sign up
            </NavLink>
          </div>
        </div>
      </div>

      <div className="mx-auto mt-12 max-w-6xl border-t border-[#e8eef1]/15 pt-6 text-xs text-[#e8eef1]/50">
        © {year} StorySphere. All rights reserved.
      </div>
    </footer>
  );
}
