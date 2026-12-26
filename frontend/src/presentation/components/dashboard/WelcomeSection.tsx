type WelcomeSectionProps = {
  displayName?: string;
};

export function WelcomeSection({ displayName = 'Reader' }: WelcomeSectionProps) {
  return (
    <section className="animate-fade-up">
      <p className="text-sm font-medium uppercase tracking-[0.14em] text-teal">Dashboard</p>
      <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
        Welcome back, {displayName}
      </h1>
      <p className="mt-2 max-w-xl text-base text-ink-soft/75">
        Pick up where you left off, or explore what the sphere suggests next.
      </p>
    </section>
  );
}
