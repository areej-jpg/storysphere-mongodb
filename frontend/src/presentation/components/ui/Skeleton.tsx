type SkeletonProps = {
  className?: string;
};

export function Skeleton({ className = '' }: SkeletonProps) {
  return <div className={['skeleton', className].join(' ')} aria-hidden="true" />;
}

export function DetailPageSkeleton({ kind = 'book' }: { kind?: 'book' | 'movie' }) {
  return (
    <div className="animate-fade-in space-y-8" aria-busy="true" aria-label="Loading">
      <div className="grid gap-8 lg:grid-cols-[220px_minmax(0,1fr)]">
        <Skeleton className="mx-auto aspect-[2/3] w-48 sm:w-56 lg:mx-0 lg:w-full" />
        <div className="space-y-4">
          <Skeleton className="h-4 w-20" />
          <Skeleton className="h-10 w-3/4 max-w-md" />
          <Skeleton className="h-5 w-1/2 max-w-sm" />
          <div className="grid gap-3 sm:grid-cols-2">
            <Skeleton className="h-24" />
            <Skeleton className="h-24" />
          </div>
          <Skeleton className="h-28 w-full" />
        </div>
      </div>
      <Skeleton className={kind === 'movie' ? 'h-40' : 'h-36'} />
      <div className="grid gap-6 lg:grid-cols-2">
        <Skeleton className="h-64" />
        <Skeleton className="h-64" />
      </div>
    </div>
  );
}

export function ProfileSkeleton() {
  return (
    <div className="animate-fade-in space-y-8" aria-busy="true" aria-label="Loading profile">
      <Skeleton className="h-48 w-full rounded-2xl" />
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
        {Array.from({ length: 6 }).map((_, i) => (
          <Skeleton key={i} className="h-16" />
        ))}
      </div>
      <div className="grid gap-6 lg:grid-cols-2">
        <Skeleton className="h-72" />
        <Skeleton className="h-72" />
      </div>
    </div>
  );
}

export function CatalogCardSkeleton() {
  return <Skeleton className="aspect-[2/3] w-full rounded-xl" />;
}
