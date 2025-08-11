// components/ErrorBoundary.tsx
import React, { Component, ErrorInfo, ReactNode } from 'react'

interface Props {
  children: ReactNode
}

interface State {
  hasError: boolean
  error?: Error
}

export class ErrorBoundary extends Component<Props, State> {
  public state: State = {
    hasError: false
  }

  public static getDerivedStateFromError(error: Error): State {
    return { hasError: true, error }
  }

  public componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error('Error caught by boundary:', error, errorInfo)
  }

  public render() {
    if (this.state.hasError) {
      return (
        <div className="container">
          <div className="card" style={{ backgroundColor: '#fee', border: '1px solid #fcc' }}>
            <h2 style={{ color: '#c33' }}>Ceva a mers greșit!</h2>
            <p>A apărut o eroare în aplicație:</p>
            {this.state.error && (
              <pre style={{ 
                background: '#f5f5f5', 
                padding: '10px', 
                borderRadius: '4px',
                overflow: 'auto'
              }}>
                {this.state.error.message}
              </pre>
            )}
            <button 
              onClick={() => this.setState({ hasError: false, error: undefined })}
              className="btn"
              style={{ marginTop: '10px' }}
            >
              Încearcă din nou
            </button>
          </div>
        </div>
      )
    }

    return this.props.children
  }
}

// Error message component for API errors
interface ErrorMessageProps {
  error: Error
  onRetry?: () => void
}

export function ErrorMessage({ error, onRetry }: ErrorMessageProps) {
  return (
    <div className="container">
      <div className="card" style={{ backgroundColor: '#fee', border: '1px solid #fcc' }}>
        <h3 style={{ color: '#c33' }}>Eroare de încărcare!</h3>
        <p>{error.message}</p>
        {onRetry && (
          <button onClick={onRetry} className="btn" style={{ marginTop: '10px' }}>
            Reîncearcă
          </button>
        )}
      </div>
    </div>
  )
}