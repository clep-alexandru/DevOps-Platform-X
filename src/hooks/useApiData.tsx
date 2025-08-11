// hooks/useApiData.ts
import { useEffect, useState, type DependencyList } from 'react'

interface UseApiDataOptions<T> {
  onSuccess?: (data: T) => void
  onError?: (error: Error) => void
}

export function useApiData<T>(
  apiCall: () => Promise<T>,
  deps: DependencyList = [],
  options: UseApiDataOptions<T> = {}
) {
  const [data, setData] = useState<T | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const refetch = () => {
    setLoading(true)
    setError(null)

    apiCall()
      .then(result => {
        setData(result)
        options.onSuccess?.(result)
      })
      .catch((err: unknown) => {
        const e = err instanceof Error ? err : new Error(String(err))
        setError(e)
        options.onError?.(e)
        console.error('API Error:', e)
      })
      .finally(() => {
        setLoading(false)
      })
  }

  useEffect(() => {
    refetch()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)

  return { data, loading, error, refetch }
}
