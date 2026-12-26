import type { ReactNode } from 'react';
import { CoverPoster } from './CoverPoster';
import { GenreChips } from './GenreChips';
import { CreditList } from './CreditList';
import { RatingSummaryCard } from './RatingSummaryCard';
import { RateWorkPanel } from './RateWorkPanel';
import { ReviewSection } from './ReviewSection';
import { AdaptationLinks } from './AdaptationLinks';
import { RecommendationRail } from './RecommendationRail';
import { ParticleField } from '@presentation/components/ui/ParticleField';
import type {
  Adaptation,
  Genre,
  PersonCredit,
  RatingSummary,
  RelatedWork,
} from '@domain/catalog/types';

type WorkDetailLayoutProps = {
  kind: 'book' | 'movie';
  workId: number;
  title: string;
  subtitle?: string | null;
  imageUrl?: string | null;
  description?: string | null;
  metaLine: string;
  creditsLabel: string;
  credits: PersonCredit[];
  genres: Genre[];
  rating: RatingSummary;
  onRatingSummaryChange: (summary: RatingSummary) => void;
  adaptations: Adaptation[];
  recommendations: RelatedWork[];
  extraMeta?: ReactNode;
};

export function WorkDetailLayout({
  kind,
  workId,
  title,
  subtitle,
  imageUrl,
  description,
  metaLine,
  creditsLabel,
  credits,
  genres,
  rating,
  onRatingSummaryChange,
  adaptations,
  recommendations,
  extraMeta,
}: WorkDetailLayoutProps) {
  const isMovie = kind === 'movie';

  return (
    <article className="animate-page-enter space-y-10 pb-10">
      <div
        className={[
          'relative px-5 py-8 sm:px-8 sm:py-10',
          isMovie ? 'cinema-surface' : 'book-surface',
        ].join(' ')}
      >
        {isMovie ? <ParticleField count={22} className="opacity-50" /> : null}

        <div className="relative grid gap-8 lg:grid-cols-[220px_minmax(0,1fr)] xl:grid-cols-[260px_minmax(0,1fr)]">
          <div className={isMovie ? 'hover-lift' : 'hover-lift'}>
            <CoverPoster
              src={imageUrl}
              alt={title}
              kind={kind}
              className={[
                'mx-auto w-48 sm:w-56 lg:mx-0 lg:w-full',
                isMovie ? 'shadow-[0_20px_60px_rgba(0,0,0,0.45)] ring-1 ring-white/10' : 'shadow-md',
              ].join(' ')}
            />
          </div>

          <div className={['min-w-0', isMovie ? 'cinema-copy' : ''].join(' ')}>
            <p
              className={[
                'text-sm font-medium uppercase tracking-[0.14em]',
                isMovie ? 'text-[#2ec4b6]' : 'text-teal',
              ].join(' ')}
            >
              {isMovie ? 'On screen' : 'On the page'}
            </p>
            <h1
              className={[
                'mt-2 font-display text-3xl font-semibold tracking-tight sm:text-4xl md:text-5xl',
                isMovie ? 'text-[#e8eef1]' : 'text-ink',
              ].join(' ')}
            >
              {title}
            </h1>
            {subtitle ? (
              <p
                className={[
                  'mt-2 font-display text-lg sm:text-xl',
                  isMovie ? 'cinema-muted' : 'text-ink/65',
                ].join(' ')}
              >
                {subtitle}
              </p>
            ) : null}
            <p className={['mt-3 text-sm', isMovie ? 'cinema-muted' : 'text-ink/55'].join(' ')}>
              {metaLine}
            </p>

            <div className="mt-6 grid gap-4 sm:grid-cols-2">
              <div className={isMovie ? 'glass-strong rounded-xl p-4' : 'glass rounded-xl p-4'}>
                <CreditList label={creditsLabel} people={credits} />
              </div>
              <div className={isMovie ? 'glass-strong rounded-xl p-4' : 'glass rounded-xl p-4'}>
                <RatingSummaryCard rating={rating} />
              </div>
            </div>

            <div className="mt-4">
              <RateWorkPanel
                kind={kind}
                workId={workId}
                rating={rating}
                onSummaryChange={onRatingSummaryChange}
              />
            </div>

            {extraMeta ? <div className="mt-4">{extraMeta}</div> : null}

            <div className="mt-6">
              <p
                className={[
                  'mb-2 text-xs font-semibold uppercase tracking-wide',
                  isMovie ? 'text-[#e8eef1]/45' : 'text-ink/40',
                ].join(' ')}
              >
                Genres
              </p>
              <GenreChips genres={genres} />
            </div>

            {description ? (
              <div className="mt-8">
                <h2
                  className={[
                    'font-display text-xl font-semibold tracking-tight',
                    isMovie ? 'text-[#e8eef1]' : 'text-ink',
                  ].join(' ')}
                >
                  About
                </h2>
                <p
                  className={[
                    'mt-3 max-w-3xl text-base leading-relaxed',
                    isMovie ? 'cinema-muted' : 'text-ink-soft/85',
                  ].join(' ')}
                >
                  {description}
                </p>
              </div>
            ) : null}
          </div>
        </div>
      </div>

      <AdaptationLinks adaptations={adaptations} currentKind={kind} />

      <div className="grid gap-10 lg:grid-cols-[minmax(0,1.2fr)_minmax(0,0.8fr)]">
        <ReviewSection kind={kind} workId={workId} />
        <RecommendationRail items={recommendations} />
      </div>
    </article>
  );
}
