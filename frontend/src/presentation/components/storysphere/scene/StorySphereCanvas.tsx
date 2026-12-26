import { Suspense, useMemo } from 'react';
import { Canvas } from '@react-three/fiber';
import { StorySphereScene } from './StorySphereScene';
import { HOMEPAGE_DEMO_NODES } from '../data/homepageDemoNodes';
import type { StoryNodeData, StorySphereMode } from '../types';

type StorySphereCanvasProps = {
  mode?: StorySphereMode;
  selectedId: string | null;
  onSelect: (node: StoryNodeData) => void;
  onClearSelection: () => void;
  nodes?: StoryNodeData[];
  cinematic?: boolean;
  /** Starting camera Z — use higher values for landing zoom-in feel */
  cameraZ?: number;
};

export function StorySphereCanvas({
  mode = 'full',
  selectedId,
  onSelect,
  onClearSelection,
  nodes,
  cinematic = false,
  cameraZ,
}: StorySphereCanvasProps) {
  const storyNodes = useMemo(() => nodes ?? HOMEPAGE_DEMO_NODES, [nodes]);
  const isPreview = mode === 'preview';
  const z = cameraZ ?? (isPreview ? 5.6 : 5.2);

  return (
    <Canvas
      className="h-full w-full touch-none"
      dpr={[1, isPreview ? 1.35 : 1.6]}
      camera={{ position: [0, 0.35, z], fov: cinematic ? 38 : 42, near: 0.1, far: 100 }}
      gl={{ antialias: true, alpha: false, powerPreference: 'high-performance' }}
      onPointerMissed={onClearSelection}
    >
      <Suspense fallback={null}>
        <StorySphereScene
          nodes={storyNodes}
          selectedId={selectedId}
          onSelect={onSelect}
          autoRotateSpeed={cinematic ? 0.06 : isPreview ? 0.16 : 0.1}
          cinematic={cinematic}
        />
      </Suspense>
    </Canvas>
  );
}
