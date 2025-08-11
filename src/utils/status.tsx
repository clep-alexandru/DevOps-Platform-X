// utils/status.tsx
import React from 'react'

export type StatusType = 'cluster' | 'node' | 'pod' | 'pipeline'

interface StatusPillProps {
  status: string
  type: StatusType
  style?: React.CSSProperties
}

export function StatusPill({ status, type, style }: StatusPillProps) {
  const getStatusClass = (status: string, type: StatusType): string => {
    const normalizedStatus = status?.toLowerCase() || 'unknown'
    
    switch (type) {
      case 'cluster':
        switch (normalizedStatus) {
          case 'connected': return 'status-up'
          case 'disconnected': return 'status-down'
          default: return 'status-warning'
        }
      
      case 'node':
        switch (normalizedStatus) {
          case 'ready': return 'status-up'
          case 'notready': 
          case 'not ready': return 'status-down'
          default: return 'status-warning'
        }
      
      case 'pod':
        switch (normalizedStatus) {
          case 'running': return 'status-up'
          case 'pending': return 'status-warning'
          case 'failed': 
          case 'error': return 'status-error'
          case 'succeeded': return 'status-success'
          default: return 'status-warning'
        }
      
      case 'pipeline':
        switch (normalizedStatus) {
          case 'active': return 'status-up'
          case 'inactive': return 'status-down'
          case 'created': return 'status-warning'
          case 'deleted': return 'status-error'
          default: return 'status-warning'
        }
      
      default:
        return 'status-warning'
    }
  }

  const statusClass = getStatusClass(status, type)
  
  return (
    <span className={`pill ${statusClass}`} style={style}>
      {status || 'Unknown'}
    </span>
  )
}