// components/Loading.tsx
import React from 'react'

interface LoadingProps {
  message?: string
}

export function Loading({ message = 'Se încarcă...' }: LoadingProps) {
  return (
    <div className="container">
      <div className="card">
        <div style={{ 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center',
          gap: '10px',
          padding: '20px' 
        }}>
          <div 
            style={{
              width: '20px',
              height: '20px',
              border: '2px solid #f3f3f3',
              borderTop: '2px solid #3498db',
              borderRadius: '50%',
              animation: 'spin 1s linear infinite'
            }}
          />
          {message}
        </div>
      </div>
    </div>
  )
}