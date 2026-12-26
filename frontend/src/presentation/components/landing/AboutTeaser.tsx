import { NavLink } from 'react-router-dom';
import { ParticleField } from '@presentation/components/ui/ParticleField';

export function AboutTeaser() {
  return (
    <section
      id="about"
      className="relative overflow-hidden border-t border-ink/10 bg-mist px-5 py-16 md:px-8 md:py-20"
    >
      <ParticleField count={18} className="opacity-40" />
      <div className="relative mx-auto max-w-6xl md:grid md:grid-cols-[1.2fr_0.8fr] md:items-end md:gap-16">
        <div>
          <h2 className="font-display text-3xl font-semibold tracking-tight text-ink md:text-4xl">
            One sphere for every telling
          </h2>
          <p className="mt-4 max-w-xl text-base leading-relaxed text-ink-soft/80 md:text-lg">
            From first edition to director’s cut, StorySphere keeps the conversation between books and films in focus —
            without the noise.
          </p>
        </div>
        <div className="mt-8 md:mt-0 md:justify-self-end">
          <NavLink
            to="/register"
            className="hover-lift inline-block bg-ink px-6 py-3 text-sm font-semibold text-mist transition hover:bg-ink-soft"
          >
            Join StorySphere
          </NavLink>
        </div>
      </div>
    </section>
  );
}
