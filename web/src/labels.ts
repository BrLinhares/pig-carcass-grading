// Portuguese labels for the enum values the API returns.
import type { BatchStatus, MeatClass, Role } from './api/types'

export const roleLabel: Record<Role, string> = {
  VETERINARIAN: 'Médico veterinário',
  RECEPTION_OPERATOR: 'Operador de recepção',
  GRADING_OPERATOR: 'Operador de tipificação',
  MANAGER: 'Gestor',
  ADMIN: 'Administrador',
  PRODUCER: 'Produtor',
}

export const batchStatusLabel: Record<BatchStatus, string> = {
  RECEIVED: 'Recebido',
  IN_SLAUGHTER: 'Em abate',
  GRADED: 'Tipificado',
  UNDER_REVIEW: 'Em revisão',
  REPORT_ISSUED: 'Laudo emitido',
}

export const meatClassLabel: Record<MeatClass, string> = {
  PREMIUM: 'Premium',
  PSE: 'PSE',
  DFD: 'DFD',
  RN: 'RN',
  UNCLASSIFIED: 'Não classificada',
}

export function formatNumber(value: number | null | undefined, digits = 2): string {
  if (value === null || value === undefined) return '—'
  return value.toLocaleString('pt-BR', { maximumFractionDigits: digits })
}
