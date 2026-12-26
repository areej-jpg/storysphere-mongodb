import { useMemo } from 'react';

type ParticleFieldProps = {
  count?: number;
  className?: string;
};

export function ParticleField({ count = 28, className = '' }: ParticleFieldProps) {
  const particles = useMemo(
    () =>
      Array.from({ length: count }, (_, index) => ({
        id: index,
        left: `${(index * 37) % 100}%`,
        top: `${(index * 53) % 100}%`,
        delay: `${(index % 8) * 0.35}s`,
        duration: `${5 + (index % 5)}s`,
        size: 2 + (index % 3),
      })),
    [count],
  );

  return (
    <div className={['particle-field', className].join(' ')} aria-hidden="true">
      {particles.map((particle) => (
        <span
          key={particle.id}
          style={{
            left: particle.left,
            top: particle.top,
            width: particle.size,
            height: particle.size,
            animationDelay: particle.delay,
            animationDuration: particle.duration,
          }}
        />
      ))}
    </div>
  );
}
