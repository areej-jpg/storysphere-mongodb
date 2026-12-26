import { NavLink } from 'react-router-dom';
import { StorySphereViewer } from '@presentation/components/storysphere';
import { ParticleField } from '@presentation/components/ui/ParticleField';

/**
 * The sample sphere is a decorative homepage effect; personal spheres require sign-in.
 */
export function Hero() {
  return (
    <section className="landing-void relative min-h-[100svh] overflow-hidden text-[#e8eef1]">
      {/* Sphere stage — zoom from “inside” the orbit outward */}
      <div
        className="animate-sphere-zoom pointer-events-none absolute inset-0 z-0"
        aria-hidden="true"
      >
        <StorySphereViewer
          mode="preview"
          immersive
          cinematic
          showLegend={false}
          className="h-full"
          frameClassName="!rounded-none !border-0"
        />
      </div>

      {/* Atmospheric overlays so brand remains readable */}
      <div
        className="pointer-events-none absolute inset-0 z-[1] bg-gradient-to-t from-[#040a0e] via-[#040a0e]/35 to-[#040a0e]/55"
        aria-hidden="true"
      />
      <div
        className="pointer-events-none absolute inset-0 z-[1] bg-gradient-to-r from-[#040a0e]/80 via-transparent to-[#040a0e]/45"
        aria-hidden="true"
      />
      <ParticleField count={36} className="z-[2] opacity-70" />

      {/* Soft vignette pulse */}
      <div
        className="pointer-events-none absolute left-1/2 top-[42%] z-[2] h-[55vmin] w-[55vmin] -translate-x-1/2 -translate-y-1/2 rounded-full bg-[#1f6b63]/15 blur-3xl"
        aria-hidden="true"
        style={{ animation: 'pulse-soft 5s ease-in-out infinite' }}
      />

      <div className="relative z-10 mx-auto flex min-h-[100svh] max-w-6xl flex-col justify-end px-5 pb-16 pt-28 md:justify-center md:px-8 md:pb-24 md:pt-24">
        <p className="animate-hero-copy delay-4 font-display text-5xl font-semibold tracking-tight text-[#e8eef1] sm:text-6xl md:text-7xl lg:text-8xl">
          StorySphere
        </p>
        <h1 className="animate-hero-copy delay-5 mt-5 max-w-xl font-display text-2xl font-medium leading-snug text-[#e8eef1]/95 sm:text-3xl md:text-4xl">
          Find the stories that connect your worlds.
        </h1>
        <p className="animate-hero-copy delay-6 mt-4 max-w-md text-base leading-relaxed text-[#e8eef1]/70 md:text-lg">
          Discover books and films, compare adaptations, and find readers whose taste overlaps with yours.
        </p>
        <div className="animate-hero-copy delay-6 mt-8 flex flex-wrap gap-3">
          <NavLink
            to="/register"
            className="hover-lift bg-teal px-6 py-3 text-sm font-semibold text-[#e8eef1] transition hover:bg-teal-deep"
          >
            Create your sphere
          </NavLink>
          <NavLink
            to="/dashboard/discover"
            className="hover-lift border border-[#e8eef1]/35 px-6 py-3 text-sm font-semibold text-[#e8eef1] transition hover:border-[#e8eef1] hover:bg-[#e8eef1]/10"
          >
            Browse stories
          </NavLink>
        </div>
      </div>
    </section>
  );
}
