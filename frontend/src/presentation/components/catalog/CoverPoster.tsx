import { useState } from 'react';

type CoverPosterProps = {
  src: string | null | undefined;
  alt: string;
  kind: 'book' | 'movie';
  className?: string;
};

export function CoverPoster({ src, alt, kind, className = '' }: CoverPosterProps) {
  const [failed, setFailed] = useState(false);
  const fallback =
    kind === 'book'
      ? 'bg-gradient-to-br from-teal/30 to-ink/20'
      : 'bg-gradient-to-br from-sand/40 to-ink/20';
  const showImage = Boolean(src) && !failed;

  return (
    <div
      className={[
        'overflow-hidden rounded-xl border border-ink/10 bg-white shadow-sm',
        className,
      ].join(' ')}
    >
      {showImage ? (
        <img
          src={src!}
          alt={alt}
          className="aspect-[2/3] h-full w-full object-cover"
          loading="lazy"
          onError={() => setFailed(true)}
        />
      ) : (
        <div className={`flex aspect-[2/3] items-center justify-center ${fallback}`}>
          <span className="font-display text-lg font-semibold text-ink/50">
            {kind === 'book' ? 'Book' : 'Film'}
          </span>
        </div>
      )}
    </div>
  );
}
