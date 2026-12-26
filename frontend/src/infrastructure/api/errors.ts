import axios from 'axios';

type ApiErrorBody = {
  message?: string;
  error?: string;
  details?: string[];
};

/**
 * Extract a user-facing message from Axios / fetch failures.
 */
export function getApiErrorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as ApiErrorBody | undefined;
    if (data?.message && typeof data.message === 'string') {
      if (data.details?.length) {
        return `${data.message}: ${data.details.join('; ')}`;
      }
      return data.message;
    }
    if (error.code === 'ECONNABORTED') {
      return 'Request timed out. Please try again.';
    }
    if (!error.response) {
      return 'Cannot reach the API. Check that the backend is running.';
    }
  }
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}
