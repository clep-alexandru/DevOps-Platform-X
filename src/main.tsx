import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter, NavLink, Route, Routes } from 'react-router-dom'
import { ErrorBoundary } from './components/ErrorBoundary'
import { NotificationProvider } from './context/NotificationContext'
import Clusters from './pages/Clusters'
import Nodes from './pages/Nodes'
import Pods from './pages/Pods'
import Pipelines from './pages/Pipelines'
import './index.css'

function AppShell() {
  return (
    <ErrorBoundary>
      <NotificationProvider>
        <BrowserRouter>
          <div className="container">
            <h1 style={{margin:'8px 0'}}>DevOps Platform X</h1>
            <div className="nav">
              <NavLink className={({isActive}) => 'btn ' + (isActive?'active':'')} to="/">
                Clusters
              </NavLink>
              <NavLink className={({isActive}) => 'btn ' + (isActive?'active':'')} to="/nodes">
                Nodes
              </NavLink>
              <NavLink className={({isActive}) => 'btn ' + (isActive?'active':'')} to="/pods">
                Pods
              </NavLink>
              <NavLink className={({isActive}) => 'btn ' + (isActive?'active':'')} to="/pipelines">
                Pipelines
              </NavLink>
            </div>
          </div>
          
          <div className="container">
            <ErrorBoundary>
              <Routes>
                <Route path="/" element={<Clusters />} />
                <Route path="/nodes" element={<Nodes />} />
                <Route path="/pods" element={<Pods />} />
                <Route path="/pipelines" element={<Pipelines />} />
              </Routes>
            </ErrorBoundary>
            <div className="footer">© DevOps Platform X</div>
          </div>
        </BrowserRouter>
      </NotificationProvider>
    </ErrorBoundary>
  )
}

ReactDOM.createRoot(document.getElementById('root')!).render(<AppShell />)