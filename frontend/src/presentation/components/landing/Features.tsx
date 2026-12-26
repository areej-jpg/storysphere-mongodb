const features = [
  {
    title: 'Adaptation map',
    body: 'Trace how a novel becomes a film — and how each telling reshapes the story.',
  },
  {
    title: 'Taste Match',
    body: 'Compare the stories two readers rated highly and see the titles and genres they share.',
  },
  {
    title: 'Personal libraries',
    body: 'Collect favorites, watchlists, and reading stacks in one shared shelf.',
  },
  {
    title: 'Your StorySphere',
    body: 'Explore a living 3D orbit made from the books and films you rate and review.',
  },
];

export function Features() {
  return (
    <section
      id="features"
      className="relative overflow-hidden bg-paper px-5 py-20 md:px-8 md:py-28"
    >
      <div
        className="pointer-events-none absolute -right-24 top-10 h-72 w-72 rounded-full bg-teal/10 blur-3xl"
        aria-hidden="true"
      />
      <div
        className="pointer-events-none absolute -left-16 bottom-0 h-64 w-64 rounded-full bg-sand/20 blur-3xl"
        aria-hidden="true"
      />

      <div className="relative mx-auto max-w-6xl">
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Inside the orbit</p>
        <h2 className="mt-3 font-display text-3xl font-semibold tracking-tight text-ink md:text-5xl">
          Built for story crossroads
        </h2>
        <p className="mt-4 max-w-2xl text-base leading-relaxed text-ink-soft/80 md:text-lg">
          Everything on StorySphere grows from the sphere — discover, compare, and remember the stories that move you.
        </p>

        <ul className="mt-14 divide-y divide-ink/10 border-y border-ink/10">
          {features.map((feature, index) => (
            <li
              key={feature.title}
              className="hover-lift grid gap-3 py-8 md:grid-cols-[minmax(0,0.9fr)_minmax(0,1.4fr)] md:gap-10 md:py-10"
            >
              <p className="font-display text-xl font-semibold text-teal md:text-2xl">
                <span className="mr-3 font-sans text-sm font-medium text-ink/40">
                  0{index + 1}
                </span>
                {feature.title}
              </p>
              <p className="text-base leading-relaxed text-ink-soft/85 md:text-lg">
                {feature.body}
              </p>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
