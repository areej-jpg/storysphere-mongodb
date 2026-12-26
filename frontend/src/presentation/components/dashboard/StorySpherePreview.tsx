import { Link } from 'react-router-dom';
import { StorySphereViewer } from '@presentation/components/storysphere/StorySphereViewer';
import { profileNodesToStorySphere } from '@presentation/components/storysphere/profileSphereNodes';
import type { ProfileSphereNode } from '@domain/profile/types';

/**
 * Compact personal sphere for the dashboard home column.
 */
export function StorySpherePreview({
  nodes,
  authenticated,
  loading,
}: {
  nodes: ProfileSphereNode[];
  authenticated: boolean;
  loading: boolean;
}) {
  if (!authenticated) {
    return (
      <section className="rounded-2xl border border-dashed border-ink/15 bg-white/50 p-6">
        <h2 className="font-display text-xl font-semibold text-ink">Your StorySphere</h2>
        <p className="mt-2 text-sm text-ink/55">Sign in to see your personal orbit of stories.</p>
        <Link to="/login" className="mt-4 inline-block text-sm font-semibold text-teal hover:text-teal-deep">Sign in →</Link>
      </section>
    );
  }

  return (
    <section className="animate-fade-up delay-3">
      <div className="mb-4 flex items-end justify-between gap-3">
        <div>
          <h2 className="font-display text-xl font-semibold tracking-tight sm:text-2xl">
            Your StorySphere
          </h2>
          <p className="mt-2 text-sm text-ink-soft/70">
            Your highly rated and reviewed books and films, arranged in your own orbit.
          </p>
        </div>
        <Link
          to="/sphere"
          className="hover-lift shrink-0 text-sm font-semibold text-teal transition hover:text-teal-deep"
        >
          Explore your sphere →
        </Link>
      </div>

      <div className="hover-glow overflow-hidden rounded-2xl">
        {loading ? (
          <div className="flex h-[280px] items-center justify-center rounded-2xl border border-ink/8 bg-void text-sm text-mist/60">
            Gathering your stories…
          </div>
        ) : nodes.length > 0 ? (
          <StorySphereViewer mode="preview" nodes={profileNodesToStorySphere(nodes)} cinematic />
        ) : (
          <div className="flex h-[280px] flex-col items-center justify-center rounded-2xl border border-dashed border-ink/15 bg-white/50 px-6 text-center">
            <p className="font-display text-lg font-semibold text-ink">Your orbit starts with a story</p>
            <p className="mt-2 max-w-sm text-sm text-ink/55">Rate a title 4 stars or higher, or publish a review, to add it to your personal sphere.</p>
            <Link to="/dashboard/discover" className="mt-4 text-sm font-semibold text-teal hover:text-teal-deep">Discover stories →</Link>
          </div>
        )}
      </div>
    </section>
  );
}
