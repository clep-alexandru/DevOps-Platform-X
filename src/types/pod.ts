export interface PodDto {
  id: string // in Java e UUID; in TS foloseste string
  name: string
  namespace?: string

  // campuri din backend
  phase?: string
  status?: string
  podIP?: string
  hostIP?: string
  restartCount?: number
  labels?: Record<string, string>

  // doar ID-urile pentru a evita recursivitatea
  clusterId?: string
  nodeId?: string
}
