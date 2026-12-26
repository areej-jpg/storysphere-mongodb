import type { Genre } from '@domain/catalog/types';

type GenreChipsProps = {
  genres: Genre[];
};

export function GenreChips({ genres }: GenreChipsProps) {
  if (!genres.length) {
    return <p className="text-sm text-ink/45">No genres listed.</p>;
  }

  return (
    <ul className="flex flex-wrap gap-2">
      {genres.map((genre) => (
        <li
          key={genre.id}
          className="rounded-md border border-ink/10 bg-mist/60 px-2.5 py-1 text-xs font-semibold uppercase tracking-wide text-ink/70"
        >
          {genre.name}
        </li>
      ))}
    </ul>
  );
}
