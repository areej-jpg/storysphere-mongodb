import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { NavLink } from 'react-router-dom';
import {
  addWorkToLibrary,
  createMyLibrary,
  deleteMyLibrary,
  getMyLibraries,
  removeWorkFromLibrary,
  updateMyLibrary,
} from '@application/usecases/manageLibraries';
import { executeCatalogSearch } from '@application/usecases/searchCatalog';
import type { LibrarySummary, SaveLibraryPayload } from '@domain/profile/types';
import type { SearchHit } from '@domain/search/types';
import { CoverPoster } from '@presentation/components/catalog/CoverPoster';
import { getApiErrorMessage } from '@infrastructure/api/errors';

export function LibraryPage() {
  const [libraries, setLibraries] = useState<LibrarySummary[]>([]);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [isPublic, setIsPublic] = useState(false);
  const [query, setQuery] = useState('');
  const [selectedLibraryId, setSelectedLibraryId] = useState<number | null>(null);
  const [hits, setHits] = useState<SearchHit[]>([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadLibraries = useCallback(async () => {
    setError(null);
    try {
      const result = await getMyLibraries();
      setLibraries(result);
      setSelectedLibraryId((current) =>
        current != null && result.some((library) => library.id === current)
          ? current
          : result[0]?.id ?? null,
      );
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not load your libraries.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadLibraries();
  }, [loadLibraries]);

  const catalogHits = useMemo(
    () => hits.filter((hit) => hit.category === 'BOOK' || hit.category === 'MOVIE'),
    [hits],
  );

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const created = await createMyLibrary({ name, description, isPublic });
      setLibraries((current) => [...current, created].sort((a, b) => a.name.localeCompare(b.name)));
      setSelectedLibraryId(created.id);
      setName('');
      setDescription('');
      setIsPublic(false);
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not create this library.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const trimmed = query.trim();
    if (!trimmed) {
      setHits([]);
      return;
    }
    setBusy(true);
    setError(null);
    try {
      const result = await executeCatalogSearch({ q: trimmed, size: 8 });
      setHits([...result.books.items, ...result.movies.items]);
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not search the catalog.'));
      setHits([]);
    } finally {
      setBusy(false);
    }
  }

  async function handleAdd(hit: SearchHit) {
    if (selectedLibraryId == null) return;
    setBusy(true);
    setError(null);
    try {
      const updated = await addWorkToLibrary(
        selectedLibraryId,
        hit.category === 'BOOK' ? { bookId: hit.id } : { movieId: hit.id },
      );
      replaceLibrary(updated);
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not add this story.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleUpdate(id: number, payload: SaveLibraryPayload) {
    setBusy(true);
    setError(null);
    try {
      replaceLibrary(await updateMyLibrary(id, payload));
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not update this library.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleDelete(library: LibrarySummary) {
    if (!window.confirm(`Delete "${library.name}" and its saved stories?`)) return;
    setBusy(true);
    setError(null);
    try {
      await deleteMyLibrary(library.id);
      setLibraries((current) => current.filter((item) => item.id !== library.id));
      setSelectedLibraryId((current) => current === library.id ? null : current);
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not delete this library.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleRemove(libraryId: number, kind: 'BOOK' | 'MOVIE', workId: number) {
    setBusy(true);
    setError(null);
    try {
      replaceLibrary(await removeWorkFromLibrary(libraryId, kind, workId));
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not remove this story.'));
    } finally {
      setBusy(false);
    }
  }

  function replaceLibrary(updated: LibrarySummary) {
    setLibraries((current) =>
      current.map((library) => library.id === updated.id ? updated : library),
    );
  }

  return (
    <div className="mx-auto max-w-6xl space-y-9 pb-12">
      <header>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Your shelf</p>
        <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
          Personal libraries
        </h1>
        <p className="mt-2 max-w-2xl text-sm leading-relaxed text-ink-soft/75">
          Build named collections across books and films. Public shelves appear on your profile; private ones stay yours.
        </p>
      </header>

      {error ? <p role="alert" className="rounded-lg bg-red-50 px-4 py-3 text-sm text-red-800">{error}</p> : null}

      <section className="rounded-2xl border border-ink/8 bg-white/70 p-5 sm:p-7">
        <h2 className="font-display text-xl font-semibold text-ink">Create a library</h2>
        <form onSubmit={handleCreate} className="mt-4 grid gap-4 sm:grid-cols-2">
          <label className="text-sm font-medium text-ink/70">
            Name
            <input
              required
              maxLength={80}
              value={name}
              onChange={(event) => setName(event.target.value)}
              placeholder="Stories for a rainy day"
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
            />
          </label>
          <label className="text-sm font-medium text-ink/70">
            Description <span className="font-normal text-ink/40">(optional)</span>
            <input
              maxLength={500}
              value={description}
              onChange={(event) => setDescription(event.target.value)}
              placeholder="What belongs on this shelf?"
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
            />
          </label>
          <label className="flex items-center gap-2 text-sm text-ink/65 sm:col-span-2">
            <input type="checkbox" checked={isPublic} onChange={(event) => setIsPublic(event.target.checked)} />
            Show this library on my public profile
          </label>
          <button
            type="submit"
            disabled={busy || !name.trim()}
            className="w-fit bg-teal px-5 py-2.5 text-sm font-semibold text-mist hover:bg-teal-deep disabled:opacity-50 sm:col-span-2"
          >
            Create library
          </button>
        </form>
      </section>

      <section className="rounded-2xl border border-ink/8 bg-white/70 p-5 sm:p-7">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Add a title</p>
          <h2 className="mt-1 font-display text-xl font-semibold text-ink">Find a book or film for a shelf</h2>
        </div>
        {libraries.length === 0 ? (
          <p className="mt-4 text-sm text-ink/55">Create a library first, then search the catalog here.</p>
        ) : (
          <>
            <form onSubmit={handleSearch} className="mt-4 flex flex-col gap-3 sm:flex-row">
              <label className="min-w-0 flex-1 text-sm">
                <span className="sr-only">Catalog search</span>
                <input
                  value={query}
                  onChange={(event) => setQuery(event.target.value)}
                  placeholder="Search books and movies"
                  className="w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
                />
              </label>
              <select
                aria-label="Choose a library"
                value={selectedLibraryId ?? ''}
                onChange={(event) => setSelectedLibraryId(Number(event.target.value))}
                className="rounded-lg border border-ink/15 bg-white px-3 py-2 text-sm"
              >
                {libraries.map((library) => <option key={library.id} value={library.id}>{library.name}</option>)}
              </select>
              <button type="submit" disabled={busy || !query.trim()} className="bg-ink px-5 py-2 text-sm font-semibold text-mist disabled:opacity-50">
                Search
              </button>
            </form>
            {catalogHits.length > 0 ? (
              <ul className="mt-5 divide-y divide-ink/8">
                {catalogHits.map((hit) => (
                  <li key={`${hit.category}-${hit.id}`} className="flex items-center gap-3 py-3">
                    <span className="min-w-0 flex-1">
                      <NavLink
                        to={hit.category === 'BOOK' ? `/dashboard/books/${hit.id}` : `/dashboard/movies/${hit.id}`}
                        className="font-semibold text-ink hover:text-teal-deep"
                      >
                        {hit.title}
                      </NavLink>
                      <span className="ml-2 text-xs uppercase text-ink/40">{hit.category.toLowerCase()}</span>
                    </span>
                    <button
                      type="button"
                      disabled={busy || selectedLibraryId == null}
                      onClick={() => void handleAdd(hit)}
                      className="border border-teal/30 px-3 py-1.5 text-sm font-semibold text-teal-deep hover:bg-teal/5 disabled:opacity-50"
                    >
                      Add to shelf
                    </button>
                  </li>
                ))}
              </ul>
            ) : query.trim() && !busy ? (
              <p className="mt-4 text-sm text-ink/50">No matching books or movies yet.</p>
            ) : null}
          </>
        )}
      </section>

      <section>
        <div className="flex items-end justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Saved by you</p>
            <h2 className="mt-1 font-display text-2xl font-semibold text-ink">Your libraries</h2>
          </div>
          <button type="button" onClick={() => void loadLibraries()} className="text-sm font-semibold text-teal hover:text-teal-deep">
            Refresh
          </button>
        </div>
        {loading ? <p className="mt-5 text-sm text-ink/50">Loading libraries…</p> : null}
        {!loading && libraries.length === 0 ? (
          <p className="mt-5 rounded-xl border border-dashed border-ink/15 p-6 text-sm text-ink/55">
            Your shelves are empty. Create a library above to start collecting stories.
          </p>
        ) : null}
        <ul className="mt-5 grid gap-5 xl:grid-cols-2">
          {libraries.map((library) => (
            <li key={library.id}>
              <LibraryCard
                library={library}
                busy={busy}
                onSave={handleUpdate}
                onDelete={handleDelete}
                onRemove={handleRemove}
              />
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}

function LibraryCard({
  library,
  busy,
  onSave,
  onDelete,
  onRemove,
}: {
  library: LibrarySummary;
  busy: boolean;
  onSave: (id: number, payload: SaveLibraryPayload) => Promise<void>;
  onDelete: (library: LibrarySummary) => Promise<void>;
  onRemove: (libraryId: number, kind: 'BOOK' | 'MOVIE', workId: number) => Promise<void>;
}) {
  const [name, setName] = useState(library.name);
  const [description, setDescription] = useState(library.description ?? '');
  const [isPublic, setIsPublic] = useState(library.isPublic);

  useEffect(() => {
    setName(library.name);
    setDescription(library.description ?? '');
    setIsPublic(library.isPublic);
  }, [library.name, library.description, library.isPublic]);

  function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    void onSave(library.id, { name, description, isPublic });
  }

  return (
    <article className="h-full rounded-2xl border border-ink/8 bg-white/70 p-5">
      <form onSubmit={save} className="space-y-3">
        <div className="flex items-start gap-3">
          <label className="min-w-0 flex-1 text-sm font-medium text-ink/70">
            Library name
            <input required maxLength={80} value={name} onChange={(event) => setName(event.target.value)} className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2" />
          </label>
          <span className="mt-6 shrink-0 text-xs text-ink/45">{library.itemCount} {library.itemCount === 1 ? 'story' : 'stories'}</span>
        </div>
        <label className="block text-sm font-medium text-ink/70">
          Description
          <input maxLength={500} value={description} onChange={(event) => setDescription(event.target.value)} className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2" />
        </label>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <label className="flex items-center gap-2 text-sm text-ink/60">
            <input type="checkbox" checked={isPublic} onChange={(event) => setIsPublic(event.target.checked)} />
            Public
          </label>
          <div className="flex gap-2">
            <button type="submit" disabled={busy || !name.trim()} className="border border-ink/15 px-3 py-1.5 text-sm font-semibold text-ink hover:border-teal/35 disabled:opacity-50">
              Save
            </button>
            <button type="button" disabled={busy} onClick={() => void onDelete(library)} className="border border-red-200 px-3 py-1.5 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50">
              Delete
            </button>
          </div>
        </div>
      </form>

      {library.previewItems.length === 0 ? (
        <p className="mt-5 border-t border-ink/8 pt-4 text-sm text-ink/45">No stories on this shelf yet.</p>
      ) : (
        <ul className="mt-5 grid grid-cols-2 gap-3 border-t border-ink/8 pt-4 sm:grid-cols-3">
          {library.previewItems.map((item) => {
            const isMovie = item.kind.toUpperCase() === 'MOVIE';
            const kind = isMovie ? 'MOVIE' : 'BOOK';
            const path = isMovie ? `/dashboard/movies/${item.workId}` : `/dashboard/books/${item.workId}`;
            return (
              <li key={`${item.kind}-${item.workId}`} className="relative min-w-0">
                <NavLink to={path} className="block">
                  <CoverPoster src={item.imageUrl} alt={item.title} kind={isMovie ? 'movie' : 'book'} className="mx-auto h-36 w-24" />
                  <span className="mt-2 block truncate text-center text-sm font-medium text-ink">{item.title}</span>
                </NavLink>
                <button
                  type="button"
                  disabled={busy}
                  onClick={() => void onRemove(library.id, kind, item.workId)}
                  aria-label={`Remove ${item.title} from ${library.name}`}
                  className="mt-2 w-full text-xs font-semibold text-red-700 hover:underline disabled:opacity-50"
                >
                  Remove
                </button>
              </li>
            );
          })}
        </ul>
      )}
    </article>
  );
}
