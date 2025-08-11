import React, { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import { api } from '../api'
import { DataTable } from '../components/DataTable'
import { Loading } from '../components/Loading'
import { PageHeader } from '../components/PageHeader'
import { SummaryCard } from '../components/SummaryCard'
import { StatusPill } from '../utils/status'
import { useFilters } from '../hooks/useFilters'
import { ErrorMessage } from '../components/ErrorBoundary'
import type { PodDto } from '../types/pod'

export default function Pods() {
  const [data, setData] = useState<PodDto[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [searchParams] = useSearchParams()
  
  const clusterId = searchParams.get('clusterId')
  const clusterName = searchParams.get('clusterName')
  const nodeId = searchParams.get('nodeId')
  const nodeName = searchParams.get('nodeName')

  // Filter setup
  const filterFunctions = {
    name: (pod: PodDto, value: string) => 
      pod.name?.toLowerCase().includes(value.toLowerCase()) ?? false,
    status: (pod: PodDto, value: string) => 
      pod.status === value,
    namespace: (pod: PodDto, value: string) => 
      pod.namespace?.toLowerCase().includes(value.toLowerCase()) ?? false
  }

  const {
    filters,
    filteredData,
    updateFilter,
    clearAllFilters,
    hasActiveFilters
  } = useFilters(data, filterFunctions)

  useEffect(() => {
    setLoading(true)
    setError(null)
    
    let loadData: Promise<PodDto[]>
    
    if (nodeId) {
      loadData = api.pods.listByNode(nodeId)
    } else if (clusterId) {
      loadData = api.pods.listByCluster(clusterId)
    } else {
      loadData = api.pods.list()
    }
    
    loadData
      .then(setData)
      .catch(setError)
      .finally(() => setLoading(false))
  }, [clusterId, nodeId])

  if (loading) {
    return <Loading message="Încărcăm pod-urile..." />
  }

  if (error) {
    return <ErrorMessage error={error} onRetry={() => window.location.reload()} />
  }

  const getTitle = () => {
    if (nodeId && nodeName) return `Pods din node: ${nodeName}`
    if (clusterId && clusterName) return `Pods din cluster: ${clusterName}`
    return 'Toate Pod-urile'
  }

  const getBackLink = () => {
    if (nodeId) return '/nodes'
    if (clusterId) return '/'
    return undefined
  }

  const getBackText = () => {
    if (nodeId) return 'Înapoi la Nodes'
    if (clusterId) return 'Înapoi la Clusters'
    return ''
  }

  const uniqueStatuses = Array.from(new Set(data.map(p => p.status).filter(Boolean)))
  const uniqueNamespaces = Array.from(new Set(data.map(p => p.namespace).filter(Boolean)))

  const summaryItems = [
    { label: 'Total Pods', value: filteredData.length },
    { label: 'Running', value: filteredData.filter(p => p.status === 'Running').length },
    { label: 'Pending', value: filteredData.filter(p => p.status === 'Pending').length },
    { label: 'Failed', value: filteredData.filter(p => p.status === 'Failed').length },
    { label: 'Succeeded', value: filteredData.filter(p => p.status === 'Succeeded').length },
    { label: 'Cu Restart', value: filteredData.filter(p => (p.restartCount ?? 0) > 0).length }
  ]

  return (
    <div className="container">
      <PageHeader 
        title={getTitle()}
        backLink={getBackLink()}
        backText={getBackText()}
      />
        
      {/* Advanced Filters */}
      <div className="card" style={{ marginBottom: '20px' }}>
        <h3>Filtre</h3>
        <div style={{ 
          display: 'grid', 
          gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', 
          gap: '15px',
          alignItems: 'end'
        }}>
          <div>
            <label style={{ display: 'block', marginBottom: '5px', fontWeight: 'bold' }}>
              Caută pod:
            </label>
            <input 
              type="text"
              placeholder="Numele pod-ului..." 
              value={filters.name || ''} 
              onChange={e => updateFilter('name', e.target.value)}
              style={{ width: '100%', padding: '8px' }}
            />
          </div>
          
          <div>
            <label style={{ display: 'block', marginBottom: '5px', fontWeight: 'bold' }}>
              Status:
            </label>
            <select 
              value={filters.status || ''} 
              onChange={e => updateFilter('status', e.target.value)}
              style={{ width: '100%', padding: '8px' }}
            >
              <option value="">Toate statusurile</option>
              {uniqueStatuses.map(status => (
                <option key={status} value={status}>{status}</option>
              ))}
            </select>
          </div>

          <div>
            <label style={{ display: 'block', marginBottom: '5px', fontWeight: 'bold' }}>
              Namespace:
            </label>
            <select 
              value={filters.namespace || ''} 
              onChange={e => updateFilter('namespace', e.target.value)}
              style={{ width: '100%', padding: '8px' }}
            >
              <option value="">Toate namespace-urile</option>
              {uniqueNamespaces.map(ns => (
                <option key={ns} value={ns}>{ns}</option>
              ))}
            </select>
          </div>

          {hasActiveFilters && (
            <button 
              onClick={clearAllFilters}
              className="btn-sm"
              style={{ alignSelf: 'end' }}
            >
              Șterge toate filtrele
            </button>
          )}
        </div>
      </div>

      <DataTable 
        data={filteredData} 
        empty={`Nu există pod-uri ${nodeId ? `în node-ul ${nodeName}` : clusterId ? `în clusterul ${clusterName}` : ''}`}
        showPagination={true}
        pageSize={15}
        columns={[
          { 
            header: 'Nume', 
            accessor: p => p.name, 
            width: '200px',
            sortable: true,
            sortKey: 'name'
          },
          { 
            header: 'Namespace', 
            accessor: p => p.namespace || '-',
            sortable: true,
            sortKey: 'namespace'
          },
          { 
            header: 'Phase', 
            accessor: p => <StatusPill status={p.phase || 'Unknown'} type="pod" />,
            sortable: true,
            sortKey: 'phase'
          },
          { 
            header: 'Status', 
            accessor: p => <StatusPill status={p.status || 'Unknown'} type="pod" />,
            sortable: true,
            sortKey: 'status'
          },
          { header: 'Pod IP', accessor: p => p.podIP || '-' },
          { header: 'Host IP', accessor: p => p.hostIP || '-' },
          { 
            header: 'Restarts', 
            accessor: p => (
              <span className={p.restartCount && p.restartCount > 0 ? 'text-warning' : ''}>
                {p.restartCount ?? 0}
              </span>
            ),
            sortable: true,
            sortKey: 'restartCount'
          },
          {
            header: 'Labels',
            accessor: p => {
              const labelCount = Object.keys(p.labels || {}).length
              return labelCount > 0 ? (
                <span 
                  title={JSON.stringify(p.labels, null, 2)} 
                  className="cursor-help"
                  style={{ cursor: 'help' }}
                >
                  {labelCount} labels
                </span>
              ) : '-'
            }
          }
        ]}
      />
      
      {filteredData.length > 0 && (
        <SummaryCard title="Sumar" items={summaryItems} />
      )}
    </div>
  )
}