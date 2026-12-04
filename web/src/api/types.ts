// Types that mirror the API DTOs.

export type Role =
  | 'VETERINARIAN'
  | 'RECEPTION_OPERATOR'
  | 'GRADING_OPERATOR'
  | 'MANAGER'
  | 'ADMIN'
  | 'PRODUCER'

export type BatchStatus = 'RECEIVED' | 'IN_SLAUGHTER' | 'GRADED' | 'UNDER_REVIEW' | 'REPORT_ISSUED'

export type MeatClass = 'PREMIUM' | 'PSE' | 'DFD' | 'RN' | 'UNCLASSIFIED'

export interface Page<T> {
  content: T[]
  page: { size: number; number: number; totalElements: number; totalPages: number }
}

export interface LoginResponse {
  token: string
  expiresAt: string
  userId: number
  name: string
  role: Role
}

export interface Supplier {
  id: number
  legalName: string
  taxId: string
  address: string | null
  phone: string | null
  email: string | null
  active: boolean
}

export interface Farm {
  id: number
  supplierId: number
  name: string
  code: string | null
  city: string | null
  state: string | null
}

export interface Batch {
  id: number
  number: string
  farmId: number
  farmName: string
  supplierId: number
  supplierName: string
  gta: string
  date: string
  loadSize: number
  sampleSize: number | null
  status: BatchStatus
}

export interface SampleResponse {
  loadSize: number
  sampleSize: number
  interval: number
  start: number
  suggestedAnimals: number[]
  markedAnimals: number
  confidence: number
  marginOfError: number
}

export interface Pig {
  id: number
  batchId: number
  number: number
  liveWeightKg: number | null
  bodyScore: number | null
  sow: boolean
}

export interface Carcass {
  id: number
  pigId: number
  pigNumber: number
  averageBackfatMm: number | null
  carcassYieldPct: number | null
  totalCarcassKg: number | null
  chillingLossPct: number | null
  leanMeatYieldPct: number | null
  chilledLeanMeatKg: number | null
  leanToFatRatio: number | null
}

export interface MeatQuality {
  id: number
  carcassId: number
  deltaPh: number | null
  hueDegrees: number | null
  chroma: number | null
  waterLossPct: number | null
  meatClass: MeatClass
  needsReview: boolean
}
