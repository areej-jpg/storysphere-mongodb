import { useRef, type ReactNode } from 'react';
import { useFrame } from '@react-three/fiber';
import type { Group, Mesh } from 'three';
import { SPHERE_RADIUS } from '../data/homepageDemoNodes';

type RotatingSphereShellProps = {
  /** Radians per second */
  speed?: number;
  children?: ReactNode;
};

/**
 * Slowly rotating group that holds the translucent shell and story nodes.
 */
export function RotatingSphereShell({ speed = 0.12, children }: RotatingSphereShellProps) {
  const groupRef = useRef<Group>(null);
  const shellRef = useRef<Mesh>(null);
  const glowRef = useRef<Mesh>(null);
  const ringRef = useRef<Mesh>(null);

  useFrame((state, delta) => {
    if (groupRef.current) {
      groupRef.current.rotation.y += delta * speed;
    }
    if (shellRef.current) {
      shellRef.current.rotation.y -= delta * speed * 0.25;
      shellRef.current.rotation.x = Math.sin(state.clock.elapsedTime * 0.15) * 0.04;
    }
    if (glowRef.current) {
      const pulse = 0.92 + Math.sin(state.clock.elapsedTime * 0.8) * 0.08;
      glowRef.current.scale.setScalar(pulse);
    }
    if (ringRef.current) {
      ringRef.current.rotation.z += delta * 0.08;
      ringRef.current.rotation.x = Math.PI / 2.4;
    }
  });

  return (
    <group ref={groupRef}>
      {/* Soft atmospheric halo */}
      <mesh ref={glowRef}>
        <sphereGeometry args={[SPHERE_RADIUS * 1.18, 32, 32]} />
        <meshBasicMaterial color="#1f6b63" transparent opacity={0.06} depthWrite={false} />
      </mesh>

      {/* Outer glass shell */}
      <mesh ref={shellRef}>
        <sphereGeometry args={[SPHERE_RADIUS, 64, 64]} />
        <meshPhysicalMaterial
          color="#1f6b63"
          transparent
          opacity={0.16}
          roughness={0.18}
          metalness={0.12}
          transmission={0.72}
          thickness={0.85}
          clearcoat={0.75}
          clearcoatRoughness={0.2}
          envMapIntensity={0.8}
        />
      </mesh>

      {/* Fine wireframe lattice */}
      <mesh>
        <sphereGeometry args={[SPHERE_RADIUS * 1.004, 36, 36]} />
        <meshBasicMaterial color="#9fd5cf" wireframe transparent opacity={0.18} />
      </mesh>

      {/* Inner core glow */}
      <mesh>
        <sphereGeometry args={[SPHERE_RADIUS * 0.22, 24, 24]} />
        <meshStandardMaterial
          color="#2ec4b6"
          emissive="#2ec4b6"
          emissiveIntensity={1.8}
          transparent
          opacity={0.55}
          toneMapped={false}
        />
      </mesh>

      {/* Orbital ring */}
      <mesh ref={ringRef}>
        <torusGeometry args={[SPHERE_RADIUS * 1.28, 0.008, 8, 96]} />
        <meshBasicMaterial color="#c4a574" transparent opacity={0.45} />
      </mesh>

      {children}
    </group>
  );
}
