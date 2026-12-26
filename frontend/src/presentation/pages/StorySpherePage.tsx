import { useEffect, useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { getMyProfile } from '@application/usecases/getUserProfile';
import type { ProfileSphereNode } from '@domain/profile/types';
import { profileNodesToStorySphere } from '@presentation/components/storysphere/profileSphereNodes';
import { StorySphereViewer } from '@presentation/components/storysphere/StorySphereViewer';
import { getApiErrorMessage } from '@infrastructure/api/errors';

/**
 * Full-viewport StorySphere — a sealed world with no dashboard chrome.
 */
export function StorySpherePage() {
  const navigate = useNavigate();
  const [nodes, setNodes] = useState<ProfileSphereNode[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    getMyProfile()
      .then((profile) => {
        if (!cancelled) setNodes(profile.sphereNodes);
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(getApiErrorMessage(err, 'Could not load your StorySphere.'));
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    function onKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        navigate('/dashboard');
      }
    }

    window.addEventListener('keydown', onKeyDown);
    return () => {
      document.body.style.overflow = previousOverflow;
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [navigate]);

  const sphereNodes = profileNodesToStorySphere(nodes);

  return (
    <div className="fixed inset-0 z-[100] bg-[#040a0e]">
      <StorySphereViewer
        mode="full"
        nodes={sphereNodes}
        immersive
        cinematic
        showLegend={false}
        className="h-full w-full"
        frameClassName="!h-full !min-h-0 !rounded-none !border-0"
      />

      {loading || error || nodes.length === 0 ? (
        <div className="absolute left-1/2 top-1/2 z-[105] w-[min(90vw,420px)] -translate-x-1/2 -translate-y-1/2 rounded-2xl border border-white/15 bg-black/60 p-6 text-center text-[#e8eef1] shadow-2xl backdrop-blur-xl">
          {loading ? (
            <p className="text-sm text-white/70">Gathering your stories…</p>
          ) : error ? (
            <p role="alert" className="text-sm text-red-200">{error}</p>
          ) : (
            <>
              <p className="font-display text-xl font-semibold">Your orbit starts with a story</p>
              <p className="mt-2 text-sm leading-relaxed text-white/65">
                Rate a book or film 4 stars or higher, or publish a review, to add it to your personal sphere.
              </p>
              <Link to="/dashboard/discover" className="mt-4 inline-block bg-teal px-4 py-2 text-sm font-semibold text-white hover:bg-teal-deep">
                Discover stories
              </Link>
            </>
          )}
        </div>
      ) : null}

      <NavLink
        to="/dashboard"
        className="absolute left-4 top-4 z-[110] rounded-full border border-white/15 bg-black/40 px-4 py-2 text-xs font-semibold uppercase tracking-[0.14em] text-[#e8eef1]/85 backdrop-blur-md transition hover:border-white/35 hover:bg-black/55 hover:text-[#e8eef1]"
      >
        Exit
      </NavLink>
    </div>
  );
}
