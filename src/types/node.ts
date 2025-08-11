export interface NodeDto {
  id: string
  name: string
  status?: string
  kubeletVersion?: string
  operatingSystem?: string
  architecture?: string
  cpuCapacity?: string
  memoryCapacity?: string
  storageCapacity?: string
}
