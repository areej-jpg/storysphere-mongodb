import { useCallback } from 'react';
import { NavLink, useParams } from 'react-router-dom';
import { getMovieDetail } from '@application/usecases/getCatalogDetail';
import type { MovieDetail, RatingSummary } from '@domain/catalog/types';
import { WorkDetailLayout } from '@presentation/components/catalog/WorkDetailLayout';
import { DetailPageSkeleton } from '@presentation/components/ui/Skeleton';
import { useAsyncResource } from '@presentation/hooks/useAsyncResource';

export function MovieDetailPage() {
  const { id } = useParams();
  const loadMovie = useCallback((movieId: string) => getMovieDetail(movieId), []);
  const { data: movie, setData: setMovie, error, loading } = useAsyncResource<MovieDetail>(
    id,
    loadMovie,
    'Could not load this movie.',
  );

  function handleRatingSummaryChange(summary: RatingSummary) {
    setMovie((current) => (current ? { ...current, rating: summary } : current));
  }

  if (loading) {
    return <DetailPageSkeleton kind="movie" />;
  }

  if (error || !movie) {
    return (
      <div className="py-16 text-center">
        <p className="text-sm text-red-700">{error ?? 'Movie not found.'}</p>
        <NavLink to="/dashboard/search" className="mt-4 inline-block text-sm font-semibold text-teal">
          Back to search
        </NavLink>
      </div>
    );
  }

  const metaLine = [
    movie.releaseYear ? `Released ${movie.releaseYear}` : null,
    movie.runtimeMinutes ? `${movie.runtimeMinutes} min` : null,
  ]
    .filter(Boolean)
    .join(' · ');

  return (
    <WorkDetailLayout
      kind="movie"
      workId={movie.id}
      title={movie.title}
      subtitle={
        movie.originalTitle && movie.originalTitle !== movie.title
          ? movie.originalTitle
          : null
      }
      imageUrl={movie.posterImageUrl}
      description={movie.synopsis}
      metaLine={metaLine || 'Release details unavailable'}
      creditsLabel="Director"
      credits={movie.directors}
      genres={movie.genres}
      rating={movie.rating}
      onRatingSummaryChange={handleRatingSummaryChange}
      adaptations={movie.adaptations}
      recommendations={movie.recommendations}
    />
  );
}
