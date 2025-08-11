// components/SummaryCard.tsx
import React from 'react'

interface SummaryItem {
  label: string
  value: string | number
  className?: string
}

interface SummaryCardProps {
  title: string
  items: SummaryItem[]
}

export function SummaryCard({ title, items }: SummaryCardProps) {
  return (
    <div className="card" style={{ marginTop: '20px' }}>
      <h3>{title}</h3>
      <div style={{ 
        display: 'grid', 
        gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', 
        gap: '20px' 
      }}>
        {items.map((item, index) => (
          <div key={index} className={item.className}>
            <strong>{item.label}:</strong> {item.value}
          </div>
        ))}
      </div>
    </div>
  )
}