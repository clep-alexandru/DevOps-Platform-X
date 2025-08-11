import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'
import { DataTable } from '../components/DataTable'
import { Loading } from '../components/Loading'
import { PageHeader } from '../components/PageHeader'
import { SummaryCard } from '../components/SummaryCard'
import { StatusPill } from '../utils/status'
import { useApiData } from '../hooks/useApiData'
import { useFilters } from '../hooks/useFilters'
import { useNotifications } from '../context/NotificationContext'
import { ErrorMessage } from '../components/ErrorBoundary'
import type { ClusterDto } from '../types/cluster'


export default function Clusters() {
  const [selectedCluster, setSelectedCluster] = useState<ClusterDto | null>(null)
  const navigate = useNavigate()
  const { addNotification } = useNotifications()

  const {
    data,
    loading,
    error,
    refetch
  } = useApiData<ClusterDto[]>(() => api.clusters.list(), [])

  // Filter setup (typed)
  const filterFunctions: Record<string, (cluster: ClusterDto, value: string) => boolean> = {
    name: (cluster, value) =>
      cluster.name?.toLowerCase().includes(value.toLowerCase()) ?? false,
    status: (cluster, value) =>
      (cluster.status ?? '') === value
  }

  const {
    filters,
    filteredData,
    updateFilter,
    clearAllFilters,
    hasActiveFilters
  } = useFilters<ClusterDto>(data ?? [], filterFunctions)

  const handleViewNodes = (cluster: ClusterDto) => {
    navigate(`/nodes?clusterId=${cluster.id}&clusterName=${encodeURIComponent(cluster.name ?? '')}`)
  }

  const handleViewPods = (cluster: ClusterDto) => {
    navigate(`/pods?clusterId=${cluster.id}&clusterName=${encodeURIComponent(cluster.name ?? '')}`)
  }

  const handleViewPipelines = (cluster: ClusterDto) => {
    navigate(`/pipelines?clusterId=${cluster.id}&clusterName=${encodeURIComponent(cluster.name ?? '')}`)
  }

  const handleUpdateStatus = async (cluster: ClusterDto, newStatus: string) => {
    try {
      await api.clusters.updateStatus(cluster.id, newStatus)
      addNotification('success', `Status-ul clusterului ${cluster.name ?? ''} a fost actualizat`)
      refetch()
    } catch (err) {
      addNotification('error', `Eroare la actualizarea status-ului: ${String(err)}`)
    }
  }

  if (loading) {
    return <Loading message="Incarcam clusterele..." />
  }

  if (error) {
    return <ErrorMessage error={error} onRetry={refetch} />
  }

  const clustersData: ClusterDto[] = data ?? []
  const uniqueStatuses = Array.from(
    new Set(
      clustersData
        .map(c => c.status)
        .filter((s): s is string => Boolean(s))
    )
  )

  const summaryItems = [
    { label: 'Total Clustere', value: filteredData.length },
    { label: 'Conectate', value: filteredData.filter(c => c.status === 'connected').length },
    { label: 'Deconectate', value: filteredData.filter(c => c.status !== 'connected').length },
    { label: 'Total Nodes', value: filteredData.reduce((sum : number, c) => sum + (c.nodesList?.length || 0), 0) },
    { label: 'Total Pods', value: filteredData.reduce((sum, c) => sum + (c.podsList?.length || 0), 0) },
    { label: 'Total Pipelines', value: filteredData.reduce((sum, c) => sum + (c.pipelines?.length || 0), 0) }
  ]

  return (
    <div className="container">
      <PageHeader
        title={selectedCluster ? `Detalii Cluster: ${selectedCluster.name}` : 'Clustere'}
        backLink={selectedCluster ? undefined : undefined}
        actions={selectedCluster ? (
          <button onClick={() => setSelectedCluster(null)} className="btn">
            Inapoi la lista
          </button>
        ) : undefined}
      />

      {!selectedCluster ? (
        <>
          {/* Filters */}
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
                  Cauta cluster:
                </label>
                <input
                  type="text"
                  placeholder="Numele clusterului..."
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

              {hasActiveFilters && (
                <button
                  onClick={clearAllFilters}
                  className="btn-sm"
                  style={{ alignSelf: 'end' }}
                >
                  Sterge filtrele
                </button>
              )}
            </div>
          </div>

          <DataTable<ClusterDto>
            data={filteredData}
            showPagination={true}
            pageSize={10}
            columns={[
              {
                header: 'Nume',
                accessor: c => c.name,
                sortable: true,
                sortKey: 'name'
              },
              {
                header: 'Status',
                accessor: c => <StatusPill status={c.status || 'unknown'} type="cluster" />,
                sortable: true,
                sortKey: 'status'
              },
              { header: 'Endpoint', accessor: c => c.endpoint || '-', width: '300px' },
              { header: 'CPU', accessor: c => (c.cpuUsage ?? '-') },
              { header: 'Mem', accessor: c => (c.memoryUsage ?? '-') },
              { header: 'Disk', accessor: c => (c.diskUsage ?? '-') },
              { header: 'Pipelines', accessor: c => c.pipelines?.length ?? 0 },
              {
                header: 'Nodes',
                accessor: c => (
                  <button
                    className="btn-link"
                    onClick={() => handleViewNodes(c)}
                    title="Vezi nodurile"
                  >
                    {c.nodesList?.length ?? 0}
                  </button>
                )
              },
              {
                header: 'Pods',
                accessor: c => (
                  <button
                    className="btn-link"
                    onClick={() => handleViewPods(c)}
                    title="Vezi pod-urile"
                  >
                    {c.podsList?.length ?? 0}
                  </button>
                )
              },
              {
                header: 'Actiuni',
accessor: c => (
  <div style={{ 
    display: 'flex', 
    gap: '6px', 
    flexWrap: 'wrap',
    justifyContent: 'center'
  }}>
    {/* Detalii Button - Primary Blue */}
    <button
      className="btn btn-sm"
      onClick={() => setSelectedCluster(c)}
      title="Vezi detalii"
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
      Info
    </button>

    {/* Nodes Button - Cyan Neon */}
    <button
      className="btn btn-sm"
      onClick={() => handleViewNodes(c)}
      title="Vezi nodurile"
      style={{
        background: 'rgba(0, 245, 255, 0.1)',
        color: '#00f5ff',
        border: '1px solid #00f5ff',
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
        boxShadow: '0 0 8px rgba(0, 245, 255, 0.3)',
        backdropFilter: 'blur(10px)',
        minWidth: '55px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 0 20px rgba(0, 245, 255, 0.6)';
        target.style.background = 'rgba(0, 245, 255, 0.2)';
        target.style.color = '#ffffff';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 0 8px rgba(0, 245, 255, 0.3)';
        target.style.background = 'rgba(0, 245, 255, 0.1)';
        target.style.color = '#00f5ff';
      }}
    >
      Nodes
    </button>

    {/* Pods Button - Green Neon */}
    <button
      className="btn btn-sm"
      onClick={() => handleViewPods(c)}
      title="Vezi pod-urile"
      style={{
        background: 'rgba(57, 255, 20, 0.1)',
        color: '#39ff14',
        border: '1px solid #39ff14',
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
        boxShadow: '0 0 8px rgba(57, 255, 20, 0.3)',
        backdropFilter: 'blur(10px)',
        minWidth: '50px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 0 20px rgba(57, 255, 20, 0.6)';
        target.style.background = 'rgba(57, 255, 20, 0.2)';
        target.style.color = '#ffffff';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 0 8px rgba(57, 255, 20, 0.3)';
        target.style.background = 'rgba(57, 255, 20, 0.1)';
        target.style.color = '#39ff14';
      }}
    >
      Pods
    </button>

    {/* Pipelines Button - Purple Neon */}
    <button
      className="btn btn-sm"
      onClick={() => handleViewPipelines(c)}
      title="Vezi pipeline-urile"
      style={{
        background: 'rgba(191, 0, 255, 0.1)',
        color: '#bf00ff',
        border: '1px solid #bf00ff',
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
        boxShadow: '0 0 8px rgba(191, 0, 255, 0.3)',
        backdropFilter: 'blur(10px)',
        minWidth: '65px',
      }}
      onMouseEnter={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(-2px)';
        target.style.boxShadow = '0 0 20px rgba(191, 0, 255, 0.6)';
        target.style.background = 'rgba(191, 0, 255, 0.2)';
        target.style.color = '#ffffff';
      }}
      onMouseLeave={(e) => {
        const target = e.target as HTMLButtonElement;
        target.style.transform = 'translateY(0)';
        target.style.boxShadow = '0 0 8px rgba(191, 0, 255, 0.3)';
        target.style.background = 'rgba(191, 0, 255, 0.1)';
        target.style.color = '#bf00ff';
      }}
    >
      Pipeline
    </button>
  </div>
),
width: '280px'
              }
            ]}
          />

          {filteredData.length > 0 && (
            <SummaryCard title="Sumar" items={summaryItems} />
          )}
        </>
      ) : (
        <ClusterDetails
          cluster={selectedCluster}
          onNavigate={path => navigate(path)}
          onUpdateStatus={handleUpdateStatus}
        />
      )}
    </div>
  )
}

interface ClusterDetailsProps {
  cluster: ClusterDto
  onNavigate: (path: string) => void
  onUpdateStatus: (cluster: ClusterDto, status: string) => void
}

function ClusterDetails({ cluster, onNavigate, onUpdateStatus }: ClusterDetailsProps) {
  const [isUpdatingStatus, setIsUpdatingStatus] = useState(false)

  const handleStatusChange = async (newStatus: string) => {
    setIsUpdatingStatus(true)
    try {
      await onUpdateStatus(cluster, newStatus)
    } finally {
      setIsUpdatingStatus(false)
    }
  }

  return (
    <div>
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '20px', marginBottom: '20px' }}>
        <div className="card">
          <h3>Informatii Generale</h3>
          <p><strong>ID:</strong> {cluster.id}</p>
          <p><strong>Nume:</strong> {cluster.name}</p>
          <p>
            <strong>Status:</strong>
            <StatusPill status={cluster.status || 'unknown'} type="cluster" style={{ marginLeft: '10px' }} />
          </p>
          <p><strong>Endpoint:</strong> {cluster.endpoint || '-'}</p>
          <p><strong>Creat:</strong> {cluster.createdAt ? new Date(cluster.createdAt).toLocaleString() : '-'}</p>
          <p><strong>Actualizat:</strong> {cluster.updatedAt ? new Date(cluster.updatedAt).toLocaleString() : '-'}</p>

          <div style={{ marginTop: '15px' }}>
            <strong>Actualizare Status:</strong>
            <div style={{ display: 'flex', gap: '5px', marginTop: '5px' }}>
              <button
                className="btn-sm"
                onClick={() => handleStatusChange('connected')}
                disabled={isUpdatingStatus || cluster.status === 'connected'}
              >
                Conectat
              </button>
              <button
                className="btn-sm"
                onClick={() => handleStatusChange('disconnected')}
                disabled={isUpdatingStatus || cluster.status === 'disconnected'}
              >
                Deconectat
              </button>
            </div>
          </div>
        </div>

        <div className="card">
          <h3>Resurse</h3>
          <p><strong>CPU Usage:</strong> {cluster.cpuUsage ?? '-'}</p>
          <p><strong>Memory Usage:</strong> {cluster.memoryUsage ?? '-'}</p>
          <p><strong>Disk Usage:</strong> {cluster.diskUsage ?? '-'}</p>
          <p><strong>Total Nodes:</strong> {cluster.nodesList?.length ?? 0}</p>
          <p><strong>Total Pods:</strong> {cluster.podsList?.length ?? 0}</p>
          <p><strong>Total Pipelines:</strong> {cluster.pipelines?.length ?? 0}</p>
        </div>
      </div>

      <div style={{ display: 'flex', gap: '10px', marginBottom: '20px' }}>
        <button
          className="btn"
          onClick={() => onNavigate(`/nodes?clusterId=${cluster.id}&clusterName=${encodeURIComponent(cluster.name ?? '')}`)}
        >
          Vezi Nodes ({cluster.nodesList?.length ?? 0})
        </button>
        <button
          className="btn"
          onClick={() => onNavigate(`/pods?clusterId=${cluster.id}&clusterName=${encodeURIComponent(cluster.name ?? '')}`)}
        >
          Vezi Pods ({cluster.podsList?.length ?? 0})
        </button>
        <button
          className="btn"
          onClick={() => onNavigate(`/pipelines?clusterId=${cluster.id}&clusterName=${encodeURIComponent(cluster.name ?? '')}`)}
        >
          Vezi Pipelines ({cluster.pipelines?.length ?? 0})
        </button>
      </div>

      {cluster.nodesList && cluster.nodesList.length > 0 && (
        <div className="card" style={{ marginBottom: '20px' }}>
          <h3>Nodes Preview</h3>
          <DataTable
            data={cluster.nodesList.slice(0, 5)}
            showPagination={false}
            columns={[
              { header: 'Nume', accessor: n => n.name },
              { header: 'Status', accessor: n => <StatusPill status={n.status || 'Unknown'} type="node" /> },
              { header: 'CPU', accessor: n => n.cpuCapacity || '-' },
              { header: 'Memory', accessor: n => n.memoryCapacity || '-' },
              { header: 'OS', accessor: n => n.operatingSystem || '-' }
            ]}
          />
          {cluster.nodesList.length > 5 && (
            <p style={{ textAlign: 'center', marginTop: '10px' }}>
              ... si inca {cluster.nodesList.length - 5} nodes
            </p>
          )}
        </div>
      )}

      {cluster.podsList && cluster.podsList.length > 0 && (
        <div className="card">
          <h3>Pods Preview</h3>
          <DataTable
            data={cluster.podsList.slice(0, 10)}
            showPagination={false}
            columns={[
              { header: 'Nume', accessor: p => p.name },
              { header: 'Namespace', accessor: p => p.namespace || '-' },
              { header: 'Status', accessor: p => <StatusPill status={p.status || 'Unknown'} type="pod" /> },
              { header: 'Pod IP', accessor: p => p.podIP || '-' },
              { header: 'Restarts', accessor: p => p.restartCount ?? 0 }
            ]}
          />
          {cluster.podsList.length > 10 && (
            <p style={{ textAlign: 'center', marginTop: '10px' }}>
              ... si inca {cluster.podsList.length - 10} pods
            </p>
          )}
        </div>
      )}
    </div>
  )
}
