import type { NodeDto } from './node'
import type { PodDto } from './pod'
import type { PipelineDto } from './pipeline'

export interface ClusterDto {
  id: string
  name: string
  endpoint?: string
  status?: string
  token?: string
  cpuUsage?: number
  memoryUsage?: number
  diskUsage?: number
  nodesList?: NodeDto[]
  podsList?: PodDto[]
  pipelines?: PipelineDto[]
  createdAt?: string
  updatedAt?: string
}

export interface ClusterCreate {
  name: string
  endpoint?: string
  token?: string
}
