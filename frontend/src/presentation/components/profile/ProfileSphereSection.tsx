import { useMemo } from 'react';
import { NavLink } from 'react-router-dom';
import { StorySphereViewer } from '@presentation/components/storysphere';
import { profileNodesToStorySphere } from '@presentation/components/storysphere/profileSphereNodes';
import type { ProfileSphereNode } from '@domain/profile/types';

type ProfileSphereSectionProps = {
  displayName: string;
  nodes: ProfileSphereNode[];
};

export function ProfileSphereSection({ displayName, nodes }: ProfileSphereSectionProps) {
  const sphereNodes = useMemo(
    () => profileNodesToStorySphere(nodes),
    [nodes],
  );

  return (
    <section className="animate-fade-up space-y-4">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Personal StorySphere</p>
        <h2 className="mt-1 font-display text-xl font-semibold tracking-tight sm:text-2xl">
          {displayName}&apos;s orbit
        </h2>
        <p className="mt-1 text-sm text-ink/55">
          High-rated and recently reviewed stories mapped onto their sphere.
        </p>
      </div>

      {sphereNodes.length > 0 ? (
        <StorySphereViewer mode="preview" nodes={sphereNodes} showLegend />
      ) : (
        <div className="flex h-48 items-center justify-center rounded-2xl border border-dashed border-ink/15 bg-white/50 text-sm text-ink/45">
          Rate or review stories to grow this sphere.
        </div>
      )}

      {nodes.length > 0 ? (
        <ul className="flex flex-wrap gap-2">
          {nodes.slice(0, 8).map((node) => {
            const to =
              node.kind.toUpperCase() === 'MOVIE'
                ? `/dashboard/movies/${node.workId}`
                : `/dashboard/books/${node.workId}`;
            return (
              <li key={`${node.kind}-${node.workId}`}>
                <NavLink
                  to={to}
                  className="inline-block rounded-md border border-ink/10 bg-white/70 px-2.5 py-1 text-xs font-medium text-ink/70 transition hover:border-teal/35 hover:text-teal-deep"
                >
                  {node.title}
                </NavLink>
              </li>
            );
          })}
        </ul>
      ) : null}
    </section>
  );
}
