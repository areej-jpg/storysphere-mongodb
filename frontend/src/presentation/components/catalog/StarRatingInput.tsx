type StarRatingInputProps = {
  value: number | null;
  onChange: (score: number) => void;
  disabled?: boolean;
  label?: string;
};

export function StarRatingInput({
  value,
  onChange,
  disabled = false,
  label = 'Your rating',
}: StarRatingInputProps) {
  return (
    <div>
      <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">{label}</p>
      <div className="mt-2 flex items-center gap-1" role="radiogroup" aria-label={label}>
        {[1, 2, 3, 4, 5].map((score) => {
          const selected = value != null && score <= value;
          return (
            <button
              key={score}
              type="button"
              role="radio"
              aria-checked={value === score}
              aria-label={`${score} star${score === 1 ? '' : 's'}`}
              disabled={disabled}
              onClick={() => onChange(score)}
              className={[
                'h-9 w-9 rounded-md text-xl leading-none transition',
                selected ? 'text-teal-deep' : 'text-ink/25 hover:text-teal',
                disabled ? 'cursor-not-allowed opacity-50' : 'cursor-pointer',
              ].join(' ')}
            >
              ★
            </button>
          );
        })}
      </div>
    </div>
  );
}
