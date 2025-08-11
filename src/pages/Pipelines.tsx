import React, { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import { api } from '../api'
import { DataTable } from '../components/DataTable'
import type { PipelineDto } from '../types/pipeline'

export default function Pipelines() {
  const [data, setData] = useState<PipelineDto[]>([])
  const [loading, setLoading] = useState(true)
  const [searchParams] = useSearchParams()
  
  const clusterId = searchParams.get('clusterId')
  const clusterName = searchParams.get('clusterName')

  useEffect(() => {
    setLoading(true)
    const loadData = clusterId 
      ? api.pipelines.listByCluster(clusterId)
      : api.pipelines.list()
    
    loadData
      .then(setData)
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [clusterId])

  if (loading) {
    return (
      <div className="container">
        <div className="card">Incarcam pipeline-urile...</div>
      </div>
    )
  }

  return (
    <div className="container">
      <div className="toolbar">
        {clusterId && clusterName ? (
          <div>
            <h2>Pipelines din cluster: {clusterName}</h2>
            <Link to="/pipelines" className="btn">Vezi toate pipeline-urile</Link>
          </div>
        ) : (
          <h2>Toate Pipeline-urile</h2>
        )}
      </div>
      <div style={{height:8}} />
      
      <DataTable 
        data={data} 
        empty={clusterId ? `Nu există pipeline-uri în clusterul ${clusterName}` : 'Nu există pipeline-uri'}
        columns={[
          { header: 'Nume', accessor: p => p.name },
          { 
            header: 'Status', 
            accessor: p => (
              <span className={`pill ${getPipelineStatusClass(p.status)}`}>
                {p.status}
              </span>
            )
          },
          { header: 'Cluster Name', accessor: p => p.clusterName || '-' },
          { header: 'Creat', accessor: p => p.createdAt ? new Date(p.createdAt).toLocaleDateString() : '-' },
          { header: 'Actualizat', accessor: p => p.updatedAt ? new Date(p.updatedAt).toLocaleDateString() : '-' },
        ]}
      />
      
      {data.length > 0 && (
        <div className="card" style={{ marginTop: '20px' }}>
          <h3>Sumar Pipelines</h3>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', gap: '20px' }}>
            <div>
              <strong>Total:</strong> {data.length}
            </div>
            <div>
              <strong>Active:</strong> {data.filter(p => p.status === 'ACTIVE').length}
            </div>
            <div>
              <strong>Inactive:</strong> {data.filter(p => p.status === 'INACTIVE').length}
            </div>
            <div>
              <strong>Created:</strong> {data.filter(p => p.status === 'CREATED').length}
            </div>
            <div>
              <strong>Deleted:</strong> {data.filter(p => p.status === 'DELETED').length}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

function getPipelineStatusClass(status: string): string {
  switch (status) {
    case 'ACTIVE': return 'status-up'
    case 'CREATED': return 'status-warning'
    case 'INACTIVE': return 'status-down'
    case 'DELETED': return 'status-error'
    default: return ''
  }
}