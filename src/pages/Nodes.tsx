import React, { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import { api } from '../api'
import { DataTable } from '../components/DataTable'
import { Loading } from '../components/Loading'
import { PageHeader } from '../components/PageHeader'
import { SummaryCard } from '../components/SummaryCard'
import { StatusPill } from '../utils/status'
import type { NodeDto } from '../types/node'

export default function Nodes() {
  const [data, setData] = useState<NodeDto[]>([])
  const [loading, setLoading] = useState(true)
  const [searchParams] = useSearchParams()
  
  const clusterId = searchParams.get('clusterId')
  const clusterName = searchParams.get('clusterName')

  useEffect(() => {
    setLoading(true)
    const loadData = clusterId 
      ? api.nodes.listByCluster(clusterId) 
      : api.nodes.list()
    
    loadData
      .then(setData)
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [clusterId])

  if (loading) {
    return <Loading message="Încărcăm node-urile..." />
  }

  const getTitle = () => {
    return clusterId && clusterName 
      ? `Nodes din cluster: ${clusterName}`
      : 'Toate Node-urile'
  }

  const getBackLink = () => {
    return clusterId ? '/' : undefined
  }

  const summaryItems = [
    { label: 'Total Nodes', value: data.length },
    { label: 'Ready', value: data.filter(n => n.status === 'Ready').length },
    { label: 'Not Ready', value: data.filter(n => n.status !== 'Ready').length },
    { label: 'Total CPU', value: data.reduce((sum, n) => sum + parseInt(n.cpuCapacity || '0'), 0) }
  ]

  return (
    <div className="container">
      <PageHeader 
        title={getTitle()}
        backLink={getBackLink()}
        backText="Înapoi la Clusters"
        actions={
          clusterId ? (
            <Link to="/nodes" className="btn">Vezi toate node-urile</Link>
          ) : undefined
        }
      />
      <div style={{height:8}} />
      
      <DataTable 
        data={data} 
        empty={clusterId ? `Nu există node-uri în clusterul ${clusterName}` : 'Nu există node-uri'}
        columns={[
          { header: 'Nume', accessor: n => n.name },
          { 
            header: 'Status', 
            accessor: n => <StatusPill status={n.status || 'Unknown'} type="node" />
          },
          { header: 'Kubelet Version', accessor: n => n.kubeletVersion || '-' },
          { header: 'OS', accessor: n => n.operatingSystem || '-' },
          { header: 'Architecture', accessor: n => n.architecture || '-' },
          { header: 'CPU Capacity', accessor: n => n.cpuCapacity || '-' },
          { header: 'Memory Capacity', accessor: n => n.memoryCapacity || '-', width: '150px' },
          { header: 'Storage Capacity', accessor: n => n.storageCapacity || '-', width: '150px' },
          { 
            header: 'Actions', 
            accessor: n => (
              <Link 
                to={`/pods?nodeId=${n.id}&nodeName=${encodeURIComponent(n.name)}`}
                className="btn-sm"
              >
                Vezi Pods
              </Link>
            ),
            width: '120px'
          }
        ]}
      />
      
      {data.length > 0 && (
        <SummaryCard title="Sumar" items={summaryItems} />
      )}
    </div>
  )
}