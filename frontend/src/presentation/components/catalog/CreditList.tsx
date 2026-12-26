import type { PersonCredit } from '@domain/catalog/types';

type CreditListProps = {
  label: string;
  people: PersonCredit[];
};

export function CreditList({ label, people }: CreditListProps) {
  if (!people.length) {
    return (
      <div>
        <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">{label}</p>
        <p className="mt-1 text-sm text-ink/50">Not available</p>
      </div>
    );
  }

  return (
    <div>
      <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">{label}</p>
      <p className="mt-1 text-base font-medium text-ink">
        {people.map((person) => person.name).join(', ')}
      </p>
    </div>
  );
}
