import { memo, useCallback, useMemo, useRef, useState } from 'react';
import { useFrame } from '@react-three/fiber';
import { Html } from '@react-three/drei';
import type { ThreeEvent } from '@react-three/fiber';
import { MathUtils, type Mesh } from 'three';
import type { StoryNodeData } from '../types';

const KIND_COLOR = {
  book: '#2ec4b6',
  movie: '#e0b35a',
} as const;

type StoryNodeProps = {
  node: StoryNodeData;
  selected: boolean;
  onSelect: (node: StoryNodeData) => void;
};

function StoryNodeComponent({ node, selected, onSelect }: StoryNodeProps) {
  const meshRef = useRef<Mesh>(null);
  const haloRef = useRef<Mesh>(null);
  const [hovered, setHovered] = useState(false);
  const color = KIND_COLOR[node.kind];

  const targetScale = useMemo(() => {
    if (selected) return 1.45;
    if (hovered) return 1.28;
    return 1;
  }, [hovered, selected]);

  useFrame((state, delta) => {
    const mesh = meshRef.current;
    if (!mesh) return;
    const next = MathUtils.damp(mesh.scale.x, targetScale, 10, delta);
    mesh.scale.setScalar(next);

    if (haloRef.current) {
      const pulse = 1.6 + Math.sin(state.clock.elapsedTime * 2.2 + node.position[0]) * 0.15;
      haloRef.current.scale.setScalar(pulse);
      const mat = haloRef.current.material as { opacity: number };
      mat.opacity = selected || hovered ? 0.35 : 0.14;
    }
  });

  const handleClick = useCallback(
    (event: ThreeEvent<MouseEvent>) => {
      event.stopPropagation();
      onSelect(node);
    },
    [node, onSelect],
  );

  return (
    <group position={node.position}>
      <mesh ref={haloRef}>
        <sphereGeometry args={[0.08, 12, 12]} />
        <meshBasicMaterial color={color} transparent opacity={0.14} depthWrite={false} />
      </mesh>
      <mesh
        ref={meshRef}
        onClick={handleClick}
        onPointerOver={(event) => {
          event.stopPropagation();
          setHovered(true);
          document.body.style.cursor = 'pointer';
        }}
        onPointerOut={() => {
          setHovered(false);
          document.body.style.cursor = 'auto';
        }}
      >
        <sphereGeometry args={[0.09, 20, 20]} />
        <meshStandardMaterial
          color={color}
          emissive={color}
          emissiveIntensity={selected || hovered ? 3.2 : 1.85}
          roughness={0.18}
          metalness={0.25}
          toneMapped={false}
        />
        {(hovered || selected) && (
          <Html distanceFactor={8} style={{ pointerEvents: 'none' }} center>
            <div className="whitespace-nowrap rounded-md border border-white/15 bg-void/90 px-2.5 py-1 text-[10px] font-semibold text-mist shadow-lg backdrop-blur">
              {node.title}
            </div>
          </Html>
        )}
      </mesh>
    </group>
  );
}

export const StoryNode = memo(StoryNodeComponent);
