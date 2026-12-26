# Frontend

React + Vite + TypeScript client for StorySphere.

## Stack

- React 19 + TypeScript + Vite
- Tailwind CSS 4
- React Router 7
- Axios; the shared client attaches the JWT access token
- Three.js + React Three Fiber + Drei for the sphere visualization

## Layout

```
src/
├── domain/           # Types and pure domain helpers
├── application/      # Use cases / orchestration
├── infrastructure/   # Axios API client and external adapters
├── presentation/     # Pages, components, App shell
│   ├── components/
│   │   ├── dashboard/  # Welcome, personal sphere, recommendations
│   │   ├── landing/    # Hero, Features, …
│   │   └── layout/     # Marketing Navbar, Footer
│   ├── layout/         # DashboardLayout (navbar + sidebar)
│   └── pages/          # Landing, auth, search, catalog, profile, libraries, settings
└── styles/           # Global styles + Tailwind theme
```

### Routes

| Path | Page |
|------|------|
| `/` | Landing |
| `/login`, `/register` | Sign in and account creation |
| `/dashboard` | Activity, personal sphere, libraries, recommendations |
| `/dashboard/discover`, `/dashboard/search` | Public discovery and categorized search |
| `/dashboard/books/:id`, `/dashboard/movies/:id` | Details, ratings, reviews, adaptations |
| `/dashboard/library`, `/dashboard/settings` | Sign-in-required library and profile preferences |
| `/dashboard/watch-parties` | Schedule, RSVP, and discuss watch parties |
| `/dashboard/users/:userId/match` | Sign-in-required Taste Match comparison |
| `/sphere` | Sign-in-required personal interactive sphere |

The landing-page sphere is a non-interactive visual effect using sample catalog nodes. Personal
spheres use each account's own highly rated and reviewed works.

```bash
npm install
npm run dev
```
