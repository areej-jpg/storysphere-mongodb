import { useCallback, useEffect, useState, type Dispatch, type SetStateAction } from 'react';
import { getApiErrorMessage } from '@infrastructure/api/errors';

type Loader<T> = (id: string) => Promise<T>;

type AsyncResource<T> = {
  data: T | null;
  setData: Dispatch<SetStateAction<T | null>>;
  error: string | null;
  loading: boolean;
  reload: () => Promise<void>;
};

export function useAsyncResource<T>(
  id: string | undefined,
  loader: Loader<T>,
  fallbackError: string,
): AsyncResource<T> {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const reload = useCallback(async () => {
    if (!id) return;
    setLoading(true);
    setError(null);
    try {
      setData(await loader(id));
    } catch (err) {
      setError(getApiErrorMessage(err, fallbackError));
      setData(null);
    } finally {
      setLoading(false);
    }
  }, [id, loader, fallbackError]);

  useEffect(() => {
    let cancelled = false;

    async function run() {
      if (!id) return;
      setLoading(true);
      setError(null);
      try {
        const next = await loader(id);
        if (!cancelled) setData(next);
      } catch (err) {
        if (!cancelled) {
          setError(getApiErrorMessage(err, fallbackError));
          setData(null);
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    void run();
    return () => {
      cancelled = true;
    };
  }, [id, loader, fallbackError]);

  return { data, setData, error, loading, reload };
}
