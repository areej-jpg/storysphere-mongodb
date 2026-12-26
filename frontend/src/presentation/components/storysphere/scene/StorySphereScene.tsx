import { OrbitControls, Stars, Sparkles } from '@react-three/drei';
import { RotatingSphereShell } from './RotatingSphereShell';
import { StoryNodes } from './StoryNodes';
import type { StoryNodeData } from '../types';

type StorySphereSceneProps = {
  nodes: StoryNodeData[];
  selectedId: string | null;
  onSelect: (node: StoryNodeData) => void;
  autoRotateSpeed?: number;
  cinematic?: boolean;
};

export function StorySphereScene({
  nodes,
  selectedId,
  onSelect,
  autoRotateSpeed = 0.12,
  cinematic = false,
}: StorySphereSceneProps) {
  return (
    <>
      <color attach="background" args={[cinematic ? '#040a0e' : '#07141a']} />
      <fog attach="fog" args={['#07141a', 10, 28]} />
      <ambientLight intensity={0.28} />
      <directionalLight position={[4, 6, 2]} intensity={1.25} color="#e8eef1" />
      <pointLight position={[-3, -2, -4]} intensity={0.75} color="#1f6b63" />
      <pointLight position={[3, 1, 4]} intensity={0.55} color="#c4a574" />
      <pointLight position={[0, 0, 0]} intensity={0.35} color="#2ec4b6" distance={6} />

      <Stars radius={48} depth={36} count={cinematic ? 2200 : 1600} factor={3.2} saturation={0} fade speed={0.55} />
      <Sparkles
        count={cinematic ? 80 : 48}
        scale={8}
        size={2.2}
        speed={0.35}
        opacity={0.55}
        color="#9fd5cf"
      />

      <RotatingSphereShell speed={autoRotateSpeed}>
        <StoryNodes nodes={nodes} selectedId={selectedId} onSelect={onSelect} />
      </RotatingSphereShell>

      <OrbitControls
        makeDefault
        enablePan={false}
        enableDamping
        dampingFactor={0.08}
        minDistance={cinematic ? 2.8 : 3.2}
        maxDistance={cinematic ? 11 : 9}
        rotateSpeed={0.65}
        zoomSpeed={0.85}
      />
    </>
  );
}
