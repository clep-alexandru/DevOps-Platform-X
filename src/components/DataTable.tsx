// components/DataTable.tsx - Enhanced and type-safe
import React, { useState, useMemo } from 'react'

interface Column<T> {
  header: string
  accessor: (row: T) => React.ReactNode
  width?: string
  sortable?: boolean
  sortKey?: string
}

interface Props<T> {
  data: T[]
  columns: Column<T>[]
  empty?: string
  pageSize?: number
  showPagination?: boolean
}

export function DataTable<T>({
  data,
  columns,
  empty = 'Nicio inregistrare',
  pageSize = 20,
  showPagination = true
}: Props<T>) {
  const [sortConfig, setSortConfig] = useState<{
    key: string
    direction: 'asc' | 'desc'
  } | null>(null)
  const [currentPage, setCurrentPage] = useState(1)

  const sortedData = useMemo(() => {
    const sc = sortConfig
    if (!sc) return data

    return [...data].sort((a, b) => {
      const column = columns.find(col => col.sortKey === sc.key)
      if (!column) return 0

      const aValue = column.accessor(a)
      const bValue = column.accessor(b)

      const aStr = String(aValue ?? '').toLowerCase()
      const bStr = String(bValue ?? '').toLowerCase()

      if (aStr < bStr) return sc.direction === 'asc' ? -1 : 1
      if (aStr > bStr) return sc.direction === 'asc' ? 1 : -1
      return 0
    })
  }, [data, sortConfig, columns])

  const paginatedData = useMemo(() => {
    if (!showPagination) return sortedData
    const startIndex = (currentPage - 1) * pageSize
    return sortedData.slice(startIndex, startIndex + pageSize)
  }, [sortedData, currentPage, pageSize, showPagination])

  const totalPages = Math.max(1, Math.ceil(sortedData.length / pageSize))

  const handleSort = (column: Column<T>) => {
    if (!column.sortable || !column.sortKey) return

    const key = column.sortKey 

    setSortConfig(prev => {
      if (prev && prev.key === key) {
        return {
          key,
          direction: prev.direction === 'asc' ? 'desc' : 'asc'
        }
      }
      return { key, direction: 'asc' }
    })
    setCurrentPage(1)
  }

  if (!data?.length) {
    return <div className="card">{empty}</div>
  }

  return (
    <div className="card" style={{ overflowX: 'auto' }}>
      <table>
        <thead>
          <tr>
            {columns.map((column, i) => (
              <th
                key={i}
                style={{
                  width: column.width,
                  cursor: column.sortable ? 'pointer' : 'default'
                }}
                onClick={() => handleSort(column)}
              >
                {column.header}
                {column.sortable && sortConfig?.key === column.sortKey && (
                  <span style={{ marginLeft: 5 }}>
                  </span>
                )}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {paginatedData.map((row, i) => (
            <tr key={i}>
              {columns.map((column, j) => (
                <td key={j}>{column.accessor(row)}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>

      {showPagination && totalPages > 1 && (
        <div
          style={{
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            gap: 10,
            marginTop: 20,
            padding: '10px 0'
          }}
        >
          <button
      className="btn btn-sm"
      onClick={() => setCurrentPage(1)}
      disabled={currentPage === 1}
      style={{
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        color: 'white',
        border: 'none',
        padding: '6px 12px',
        borderRadius: '15px',
        cursor: 'pointer',
        fontSize: '11px',
        fontFamily: 'Rajdhani, sans-serif',
        fontWeight: '600',
        textTransform: 'uppercase',
        letterSpacing: '0.5px',
        position: 'relative',
        overflow: 'hidden',
        transition: 'all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)',
        boxShadow: '0 2px 8px rgba(102, 126, 234, 0.4)',
        minWidth: '55px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 4px 15px rgba(102, 126, 234, 0.6), 0 0 15px rgba(0, 245, 255, 0.3)';
        target.style.background = 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 2px 8px rgba(102, 126, 234, 0.4)';
        target.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)';
      }}
    >
      Prima
    </button>
          <button
            onClick={() => setCurrentPage(prev => Math.max(1, prev - 1))}
            disabled={currentPage === 1}
            className="btn btn-sm"
            style={{
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        color: 'white',
        border: 'none',
        padding: '6px 12px',
        borderRadius: '15px',
        cursor: 'pointer',
        fontSize: '11px',
        fontFamily: 'Rajdhani, sans-serif',
        fontWeight: '600',
        textTransform: 'uppercase',
        letterSpacing: '0.5px',
        position: 'relative',
        overflow: 'hidden',
        transition: 'all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)',
        boxShadow: '0 2px 8px rgba(102, 126, 234, 0.4)',
        minWidth: '55px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 4px 15px rgba(102, 126, 234, 0.6), 0 0 15px rgba(0, 245, 255, 0.3)';
        target.style.background = 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 2px 8px rgba(102, 126, 234, 0.4)';
        target.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)';
      }}

          >
            Anterioara
          </button>

          <span style={{ margin: '0 10px' }}>
            Pagina {currentPage} din {totalPages}
          </span>

          <button
            onClick={() => setCurrentPage(prev => Math.min(totalPages, prev + 1))}
            disabled={currentPage === totalPages}
            className="btn btn-sm"
            style={{
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        color: 'white',
        border: 'none',
        padding: '6px 12px',
        borderRadius: '15px',
        cursor: 'pointer',
        fontSize: '11px',
        fontFamily: 'Rajdhani, sans-serif',
        fontWeight: '600',
        textTransform: 'uppercase',
        letterSpacing: '0.5px',
        position: 'relative',
        overflow: 'hidden',
        transition: 'all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)',
        boxShadow: '0 2px 8px rgba(102, 126, 234, 0.4)',
        minWidth: '55px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 4px 15px rgba(102, 126, 234, 0.6), 0 0 15px rgba(0, 245, 255, 0.3)';
        target.style.background = 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 2px 8px rgba(102, 126, 234, 0.4)';
        target.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)';
      }}

          >
            Urmatoarea
          </button>
          <button
            onClick={() => setCurrentPage(totalPages)}
            disabled={currentPage === totalPages}
            className="btn btn-sm"
            style={{
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        color: 'white',
        border: 'none',
        padding: '6px 12px',
        borderRadius: '15px',
        cursor: 'pointer',
        fontSize: '11px',
        fontFamily: 'Rajdhani, sans-serif',
        fontWeight: '600',
        textTransform: 'uppercase',
        letterSpacing: '0.5px',
        position: 'relative',
        overflow: 'hidden',
        transition: 'all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)',
        boxShadow: '0 2px 8px rgba(102, 126, 234, 0.4)',
        minWidth: '55px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 4px 15px rgba(102, 126, 234, 0.6), 0 0 15px rgba(0, 245, 255, 0.3)';
        target.style.background = 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 2px 8px rgba(102, 126, 234, 0.4)';
        target.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)';
      }}

          >
            Ultima
          </button>
        </div>
      )}

      {showPagination && (
        <div
          style={{
            textAlign: 'center',
            marginTop: 10,
            color: '#666',
            fontSize: 14
          }}
        >
          Afisez {paginatedData.length} din {sortedData.length} inregistrari.
        </div>
      )}
    </div>
  )
}
