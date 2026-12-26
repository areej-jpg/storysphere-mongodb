import { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { executeCatalogSearch } from '@application/usecases/searchCatalog';
import type { GlobalSearchResult, SearchCategoryKey } from '@domain/search/types';
import { GlobalSearchBar } from '@presentation/components/search/GlobalSearchBar';
import { SearchCategorySection } from '@presentation/components/search/SearchCategorySection';

const PAGE_SIZE = 8;

export function GlobalSearchPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const query = (searchParams.get('q') ?? '').trim();

  const pages = useMemo(
    () => ({
      books: Number(searchParams.get('booksPage') ?? 0) || 0,
      movies: Number(searchParams.get('moviesPage') ?? 0) || 0,
      authors: Number(searchParams.get('authorsPage') ?? 0) || 0,
      directors: Number(searchParams.get('directorsPage') ?? 0) || 0,
    }),
    [searchParams],
  );

  const [result, setResult] = useState<GlobalSearchResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function run() {
      if (!query) {
        setResult(null);
        setError(null);
        return;
      }

      setLoading(true);
      setError(null);
      try {
        const data = await executeCatalogSearch({
          q: query,
          size: PAGE_SIZE,
          booksPage: pages.books,
          moviesPage: pages.movies,
          authorsPage: pages.authors,
          directorsPage: pages.directors,
        });
        if (!cancelled) {
          setResult(data);
        }
      } catch {
        if (!cancelled) {
          setError(
            'Could not reach the StorySphere API. Start the backend with: cd backend && mvn spring-boot:run',
          );
          setResult(null);
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void run();
    return () => {
      cancelled = true;
    };
  }, [query, pages.books, pages.movies, pages.authors, pages.directors]);

  function updateCategoryPage(category: SearchCategoryKey, page: number) {
    const next = new URLSearchParams(searchParams);
    next.set('q', query);
    next.set(`${category}Page`, String(Math.max(0, page)));
    setSearchParams(next, { replace: true });
  }

  const totalHits = result
    ? result.books.totalElements
      + result.movies.totalElements
      + result.authors.totalElements
      + result.directors.totalElements
    : 0;

  return (
    <div className="animate-fade-up space-y-8 pb-10">
      <div>
        <p className="text-sm font-medium uppercase tracking-[0.14em] text-teal">Search</p>
        <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
          Find stories & people
        </h1>
        <p className="mt-2 max-w-2xl text-base text-ink-soft/75">
          Search across books, movies, authors, and directors.
        </p>
      </div>

      <GlobalSearchBar initialQuery={query} className="max-w-2xl" />

      {!query ? (
        <p className="text-sm text-ink/50">Enter a query to search the catalog.</p>
      ) : null}

      {error ? (
        <p className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800">
          {error}
        </p>
      ) : null}

      {query && !error ? (
        <p className="text-sm text-ink/55">
          {loading
            ? `Searching for “${query}”…`
            : `Showing categorized results for “${query}” · ${totalHits} total hit${totalHits === 1 ? '' : 's'}`}
        </p>
      ) : null}

      {result ? (
        <div className="grid gap-6 lg:grid-cols-2">
          <SearchCategorySection
            title="Books"
            page={result.books}
            accent="bg-teal"
            loading={loading}
            onPageChange={(page) => updateCategoryPage('books', page)}
          />
          <SearchCategorySection
            title="Movies"
            page={result.movies}
            accent="bg-sand"
            loading={loading}
            onPageChange={(page) => updateCategoryPage('movies', page)}
          />
          <SearchCategorySection
            title="Authors"
            page={result.authors}
            accent="bg-ink-soft"
            loading={loading}
            onPageChange={(page) => updateCategoryPage('authors', page)}
          />
          <SearchCategorySection
            title="Directors"
            page={result.directors}
            accent="bg-teal-deep"
            loading={loading}
            onPageChange={(page) => updateCategoryPage('directors', page)}
          />
        </div>
      ) : null}
    </div>
  );
}
