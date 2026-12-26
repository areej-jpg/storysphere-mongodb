import { useCallback } from 'react';
import { NavLink, useParams } from 'react-router-dom';
import { getBookDetail } from '@application/usecases/getCatalogDetail';
import type { BookDetail, RatingSummary } from '@domain/catalog/types';
import { WorkDetailLayout } from '@presentation/components/catalog/WorkDetailLayout';
import { DetailPageSkeleton } from '@presentation/components/ui/Skeleton';
import { useAsyncResource } from '@presentation/hooks/useAsyncResource';

export function BookDetailPage() {
  const { id } = useParams();
  const loadBook = useCallback((bookId: string) => getBookDetail(bookId), []);
  const { data: book, setData: setBook, error, loading } = useAsyncResource<BookDetail>(
    id,
    loadBook,
    'Could not load this book.',
  );

  function handleRatingSummaryChange(summary: RatingSummary) {
    setBook((current) => (current ? { ...current, rating: summary } : current));
  }

  if (loading) {
    return <DetailPageSkeleton kind="book" />;
  }

  if (error || !book) {
    return (
      <div className="py-16 text-center">
        <p className="text-sm text-red-700">{error ?? 'Book not found.'}</p>
        <NavLink to="/dashboard/search" className="mt-4 inline-block text-sm font-semibold text-teal">
          Back to search
        </NavLink>
      </div>
    );
  }

  const authorNames = book.authors.map((a) => a.name).join(', ') || 'Unknown author';

  return (
    <WorkDetailLayout
      kind="book"
      workId={book.id}
      title={book.title}
      subtitle={book.subtitle}
      imageUrl={book.coverImageUrl}
      description={book.synopsis}
      metaLine={[authorNames, book.publicationYear, book.publisher].filter(Boolean).join(' · ')}
      creditsLabel="Authors"
      credits={book.authors}
      genres={book.genres}
      rating={book.rating}
      onRatingSummaryChange={handleRatingSummaryChange}
      adaptations={book.adaptations}
      recommendations={book.recommendations}
    />
  );
}
