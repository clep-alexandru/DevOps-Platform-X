// src/api/index.ts
import type { ClusterDto } from './types/cluster'
import type { PipelineDto } from './types/pipeline'
import type { NodeDto } from './types/node'
import type { PodDto } from './types/pod'

const BASE_URL = '' // gol pentru ca Vite va folosi proxy-ul

type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

interface RequestOptions<TBody = unknown> {
  method?: HttpMethod
  body?: TBody
  headers?: Record<string, string>
  credentials?: RequestCredentials
  signal?: AbortSignal
  query?: Record<string, string | number | boolean | null | undefined>
}

function buildUrl(path: string, query?: RequestOptions['query']) {
  const url = new URL(path, window.location.origin) // path: /api/...
  if (query) {
    for (const [k, v] of Object.entries(query)) {
      if (v !== undefined && v !== null) {
        url.searchParams.set(k, String(v))
      }
    }
  }
  return url.toString()
}

async function request<TResp = unknown, TBody = unknown>(
  path: string,
  { method = 'GET', body, headers, credentials, signal, query }: RequestOptions<TBody> = {}
): Promise<TResp> {
  const hasBody = body !== undefined
  const res = await fetch(buildUrl(path, query), {
    method,
    headers: {
      ...(hasBody ? { 'Content-Type': 'application/json' } : {}),
      ...headers,
    },
    credentials,
    signal,
    body: hasBody ? JSON.stringify(body) : undefined,
  })

  if (res.status === 204) return undefined as unknown as TResp

  const text = await res.text()
  let data: unknown
  try {
    data = text ? JSON.parse(text) : undefined
  } catch {
    data = text
  }

  if (!res.ok) {
    const msg =
      (data && typeof data === 'object' && 'message' in data
        ? (data as any).message
        : undefined) ||
      res.statusText ||
      'Request failed'
    throw new Error(`${res.status} ${msg}`)
  }
  return data as TResp
}

// metode scurte
const get   = <T>(path: string, opts?: Omit<RequestOptions, 'method' | 'body'>) =>
  request<T>(path, { ...opts, method: 'GET' })

const post  = <TResp, TBody = unknown>(path: string, body?: TBody, opts?: Omit<RequestOptions, 'method'>) =>
  request<TResp, TBody>(path, { ...opts, method: 'POST', body })

const put   = <TResp, TBody = unknown>(path: string, body?: TBody, opts?: Omit<RequestOptions, 'method'>) =>
  request<TResp, TBody>(path, { ...opts, method: 'PUT', body })

const patch = <TResp, TBody = unknown>(path: string, body?: TBody, opts?: Omit<RequestOptions, 'method'>) =>
  request<TResp, TBody>(path, { ...opts, method: 'PATCH', body })

const del   = <TResp>(path: string, opts?: Omit<RequestOptions, 'method' | 'body'>) =>
  request<TResp>(path, { ...opts, method: 'DELETE' })

// API organizat
export const api = {
  clusters: {
    list: (query?: RequestOptions['query']) =>
      get<ClusterDto[]>('/api/clusters', { query }),
    updateStatus: (id: string | number, status: string) =>
      put<ClusterDto>(`/api/clusters/${id}/status`, { status }),
  },
  pipelines: {
    list: (query?: Record<string, any>) =>
      get<PipelineDto[]>('/api/pipelines', { query }),
    listByCluster: (clusterId: string | number, query?: Record<string, any>) =>
      get<PipelineDto[]>(`/api/clusters/${clusterId}/pipelines`, { query }),
    listByNode: (nodeId: string | number, query?: Record<string, any>) =>
      get<PipelineDto[]>(`/api/nodes/${nodeId}/pipelines`, { query }),
  },
  nodes: {
    list: (query?: RequestOptions['query']) =>
      get<NodeDto[]>('/api/nodes', { query }),
    listByCluster: (clusterId: string | number, query?: RequestOptions['query']) =>
      get<NodeDto[]>(`/api/clusters/${clusterId}/nodes`, { query }),
  },
  pods: {
    list: (query?: Record<string, any>) =>
      get<PodDto[]>('/api/pods', { query }),
    listByCluster: (clusterId: string | number, query?: Record<string, any>) =>
      get<PodDto[]>(`/api/clusters/${clusterId}/pods`, { query }),
    listByNode: (nodeId: string | number, query?: Record<string, any>) =>
      get<PodDto[]>(`/api/nodes/${nodeId}/pods`, { query }),
  },
}

export const http = { get, post, put, patch, del }
export default api
