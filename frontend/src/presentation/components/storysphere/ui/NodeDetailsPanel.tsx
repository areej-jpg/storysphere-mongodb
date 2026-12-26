import type { StoryNodeData } from '../types';

type NodeDetailsPanelProps = {
  node: StoryNodeData | null;
  onClose: () => void;
  /** Dark glass style for the immersive sphere world */
  tone?: 'paper' | 'void';
};

export function NodeDetailsPanel({ node, onClose, tone = 'paper' }: NodeDetailsPanelProps) {
  const isVoid = tone === 'void';

  if (!node) {
    return (
      <aside
        className={[
          'rounded-xl border p-5 text-sm',
          isVoid
            ? 'border-white/10 bg-transparent text-[#e8eef1]/55'
            : 'border-ink/10 bg-white/70 text-ink/55',
        ].join(' ')}
      >
        Click a glowing node to view story details.
      </aside>
    );
  }

  const kindLabel = node.kind === 'book' ? 'Book' : 'Movie';
  const kindTone = isVoid
    ? node.kind === 'book'
      ? 'bg-[#2ec4b6]/20 text-[#2ec4b6]'
      : 'bg-[#e0b35a]/20 text-[#e0b35a]'
    : node.kind === 'book'
      ? 'bg-teal/15 text-teal-deep'
      : 'bg-sand/30 text-ink-soft';

  return (
    <aside
      className={[
        'animate-fade-in rounded-xl border p-5',
        isVoid
          ? 'border-transparent bg-transparent text-[#e8eef1]'
          : 'border-ink/10 bg-white/80 text-ink shadow-sm',
      ].join(' ')}
    >
      <div className="flex items-start justify-between gap-3">
        <div>
          <span
            className={`inline-block rounded px-2 py-0.5 text-[11px] font-semibold uppercase tracking-wide ${kindTone}`}
          >
            {kindLabel}
          </span>
          <h3
            className={[
              'mt-2 font-display text-xl font-semibold tracking-tight',
              isVoid ? 'text-[#e8eef1]' : 'text-ink',
            ].join(' ')}
          >
            {node.title}
          </h3>
          <p className={['mt-1 text-sm', isVoid ? 'text-[#e8eef1]/55' : 'text-ink/55'].join(' ')}>
            {node.creator}
          </p>
        </div>
        <button
          type="button"
          onClick={onClose}
          className={[
            'shrink-0 p-1.5 transition',
            isVoid ? 'text-[#e8eef1]/45 hover:text-[#e8eef1]' : 'text-ink/45 hover:text-ink',
          ].join(' ')}
          aria-label="Close details"
        >
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none" aria-hidden="true">
            <path d="M4 4l8 8M12 4L4 12" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" />
          </svg>
        </button>
      </div>
      <p
        className={[
          'mt-4 text-sm leading-relaxed',
          isVoid ? 'text-[#e8eef1]/75' : 'text-ink-soft/80',
        ].join(' ')}
      >
        {node.synopsis}
      </p>
    </aside>
  );
}
