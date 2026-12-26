import { lazy, Suspense, useCallback, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { NodeDetailsPanel } from './ui/NodeDetailsPanel';
import {
  HOMEPAGE_DEMO_NODES,
  fibonacciSpherePoint,
  scaleToRadius,
  SPHERE_RADIUS,
} from './data/homepageDemoNodes';
import { storyNodePath, type StoryNodeData, type StorySphereMode } from './types';

const StorySphereCanvas = lazy(() =>
  import('./scene/StorySphereCanvas').then((module) => ({ default: module.StorySphereCanvas })),
);

type StorySphereViewerProps = {
  mode?: StorySphereMode;
  className?: string;
  showLegend?: boolean;
  /** When provided, renders these nodes instead of the decorative homepage sample. */
  nodes?: StoryNodeData[];
  cinematic?: boolean;
  /** Edge-to-edge sphere without chrome (landing / full world). */
  immersive?: boolean;
  frameClassName?: string;
};

export function layoutSphereNodes(
  items: Omit<StoryNodeData, 'position'>[],
  radius = SPHERE_RADIUS,
): StoryNodeData[] {
  if (!items.length) return [];
  return items.map((item, index) => ({
    ...item,
    position: scaleToRadius(fibonacciSpherePoint(index, items.length), radius),
  }));
}

function CanvasFallback() {
  return (
    <div className="flex h-full w-full items-center justify-center bg-void text-sm text-mist/60">
      Entering StorySphere…
    </div>
  );
}

export function StorySphereViewer({
  mode = 'full',
  className = '',
  showLegend = true,
  nodes: nodesProp,
  cinematic = false,
  immersive = false,
  frameClassName = '',
}: StorySphereViewerProps) {
  const navigate = useNavigate();
  const nodes = useMemo(
    () => nodesProp ?? HOMEPAGE_DEMO_NODES,
    [nodesProp],
  );
  const [selected, setSelected] = useState<StoryNodeData | null>(null);

  const handleSelect = useCallback(
    (node: StoryNodeData) => {
      const path = storyNodePath(node);
      if (path) {
        navigate(path);
        return;
      }
      setSelected(node);
    },
    [navigate],
  );

  const handleClear = useCallback(() => {
    setSelected(null);
  }, []);

  const isPreview = mode === 'preview';
  const showSidePanel = !immersive && !isPreview;
  const showOverlayPanel = immersive && Boolean(selected);
  const showPreviewPanel = isPreview && Boolean(selected) && !immersive;

  return (
    <div className={['relative', className].join(' ')}>
      <div
        className={[
          immersive ? 'h-full' : 'grid gap-4',
          immersive || isPreview ? 'grid-cols-1' : 'lg:grid-cols-[minmax(0,1.4fr)_minmax(260px,0.7fr)]',
        ].join(' ')}
      >
        <div
          className={[
            'relative overflow-hidden bg-void',
            immersive
              ? 'absolute inset-0 h-full w-full border-0'
              : [
                  'rounded-2xl border border-ink/10',
                  isPreview ? 'h-[280px] sm:h-[320px]' : 'h-[min(70vh,640px)] min-h-[420px]',
                ].join(' '),
            frameClassName,
          ].join(' ')}
        >
          <Suspense fallback={<CanvasFallback />}>
            <StorySphereCanvas
              mode={mode}
              nodes={nodes}
              selectedId={selected?.id ?? null}
              onSelect={handleSelect}
              onClearSelection={handleClear}
              cinematic={cinematic || immersive}
              cameraZ={immersive ? 4.2 : undefined}
            />
          </Suspense>

          {showLegend && !immersive ? (
            <div className="pointer-events-none absolute bottom-3 left-3 flex gap-3 rounded-md bg-void/70 px-3 py-2 text-[11px] text-mist/85 backdrop-blur">
              <span className="inline-flex items-center gap-1.5">
                <span className="h-2 w-2 rounded-full bg-[#2ec4b6] shadow-[0_0_8px_#2ec4b6]" />
                Book
              </span>
              <span className="inline-flex items-center gap-1.5">
                <span className="h-2 w-2 rounded-full bg-[#e0b35a] shadow-[0_0_8px_#e0b35a]" />
                Movie
              </span>
            </div>
          ) : null}

          {!immersive ? (
            <p className="pointer-events-none absolute right-3 top-3 hidden rounded-md bg-void/65 px-2.5 py-1 text-[11px] text-mist/70 backdrop-blur sm:block">
              Drag to orbit · Scroll to zoom · Click a node to open
            </p>
          ) : null}

          {showOverlayPanel ? (
            <div className="absolute inset-x-0 bottom-0 z-10 p-4 sm:inset-x-auto sm:bottom-6 sm:left-1/2 sm:w-full sm:max-w-md sm:-translate-x-1/2 sm:px-0">
              <div className="rounded-2xl border border-white/15 bg-black/55 p-1 shadow-2xl backdrop-blur-xl">
                <NodeDetailsPanel node={selected} onClose={handleClear} tone="void" />
              </div>
            </div>
          ) : null}
        </div>

        {showSidePanel ? <NodeDetailsPanel node={selected} onClose={handleClear} /> : null}
        {showPreviewPanel ? <NodeDetailsPanel node={selected} onClose={handleClear} /> : null}
      </div>
    </div>
  );
}
