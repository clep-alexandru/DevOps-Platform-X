// src/types/pipeline.ts
export interface PipelineDto {
  id: string
  name: string
  status: 'ACTIVE' | 'INACTIVE' | 'CREATED' | 'DELETED' | string
  clusterName?: string
  createdAt?: string
  updatedAt?: string
}
