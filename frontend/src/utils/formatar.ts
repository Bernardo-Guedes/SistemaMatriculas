import type { StatusDisciplina, StatusMatricula, StatusPeriodo, TipoMatricula } from '../types'

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export const formatarMoeda = (valor: number) => moeda.format(valor)

/** "2027-02-10" -> "10/02/2027" (sem conversão de fuso) */
export function formatarData(iso: string | null | undefined): string {
  if (!iso) return '-'
  const [ano, mes, dia] = iso.slice(0, 10).split('-')
  return `${dia}/${mes}/${ano}`
}

export function formatarDataHora(iso: string | null | undefined): string {
  if (!iso) return '-'
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}

type Tom = 'neutro' | 'sucesso' | 'aviso' | 'perigo' | 'info'

export const statusDisciplina: Record<StatusDisciplina, { rotulo: string; tom: Tom }> = {
  ABERTA: { rotulo: 'Inscrições abertas', tom: 'info' },
  LOTADA: { rotulo: 'Lotada', tom: 'aviso' },
  ATIVA: { rotulo: 'Ativa', tom: 'sucesso' },
  CANCELADA: { rotulo: 'Cancelada', tom: 'perigo' },
}

export const statusPeriodo: Record<StatusPeriodo, { rotulo: string; tom: Tom }> = {
  PLANEJADO: { rotulo: 'Planejado', tom: 'neutro' },
  ABERTO: { rotulo: 'Período aberto', tom: 'sucesso' },
  ENCERRADO: { rotulo: 'Encerrado', tom: 'neutro' },
}

export const statusMatricula: Record<StatusMatricula, { rotulo: string; tom: Tom }> = {
  ATIVA: { rotulo: 'Ativa', tom: 'sucesso' },
  CANCELADA: { rotulo: 'Cancelada', tom: 'neutro' },
  DISCIPLINA_CANCELADA: { rotulo: 'Disciplina cancelada', tom: 'perigo' },
}

export const tipoMatricula: Record<TipoMatricula, string> = {
  OBRIGATORIA: 'Obrigatória (1ª opção)',
  OPTATIVA: 'Optativa',
}
