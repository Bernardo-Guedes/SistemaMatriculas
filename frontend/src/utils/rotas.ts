import type { Perfil } from '../types'

/** Página inicial de cada perfil após o login. */
export const rotaInicial: Record<Perfil, string> = {
  ALUNO: '/aluno/matricula',
  PROFESSOR: '/professor/disciplinas',
  SECRETARIA: '/secretaria/curriculos',
}
