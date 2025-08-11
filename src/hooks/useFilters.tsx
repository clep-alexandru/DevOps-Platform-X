import { useState, useMemo } from 'react'

export function useFilters<T>(
  data: T[],
  filterFunctions: Record<string, (item: T, value: string) => boolean>
) {
  const [filters, setFilters] = useState<Record<string, string>>({})

  const filteredData = useMemo(() => {
    return data.filter(item => {
      return Object.entries(filters).every(([key, value]) => {
        if (!value) return true
        const filterFn = filterFunctions[key]
        return filterFn ? filterFn(item, value) : true
      })
    })
  }, [data, filters, filterFunctions])

  const updateFilter = (key: string, value: string) => {
    setFilters(prev => ({ ...prev, [key]: value }))
  }

  const clearFilter = (key: string) => {
    setFilters(prev => {
      const newFilters = { ...prev }
      delete newFilters[key]
      return newFilters
    })
  }

  const clearAllFilters = () => {
    setFilters({})
  }

  return {
    filters,
    filteredData,
    updateFilter,
    clearFilter,
    clearAllFilters,
    hasActiveFilters: Object.values(filters).some(Boolean)
  }
}
