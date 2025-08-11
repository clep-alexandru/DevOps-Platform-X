// components/PageHeader.tsx
import React from 'react'
import { Link } from 'react-router-dom'

interface PageHeaderProps {
  title: string
  subtitle?: string
  backLink?: string
  backText?: string
  actions?: React.ReactNode
}

export function PageHeader({ 
  title, 
  subtitle, 
  backLink, 
  backText = 'Înapoi',
  actions 
}: PageHeaderProps) {
  return (
    <div className="toolbar">
      <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '10px' }}>
        <h2>{title}</h2>
        {backLink && (
          <Link to={backLink} className="btn">
            {backText}
          </Link>
        )}
        {actions && <div style={{ marginLeft: 'auto' }}>{actions}</div>}
      </div>
      {subtitle && (
        <p style={{ margin: '0 0 10px 0', color: '#666' }}>{subtitle}</p>
      )}
    </div>
  )
}