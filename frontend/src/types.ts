export type Perfil = 'ALUNO' | 'PROFESSOR' | 'SECRETARIA'
export type StatusDisciplina = 'ABERTA' | 'LOTADA' | 'ATIVA' | 'CANCELADA'
export type StatusPeriodo = 'PLANEJADO' | 'ABERTO' | 'ENCERRADO'
export type TipoMatricula = 'OBRIGATORIA' | 'OPTATIVA'
export type StatusMatricula = 'ATIVA' | 'CANCELADA' | 'DISCIPLINA_CANCELADA'

export interface Usuario {
  id: string
  nome: string
  email: string | null
  login: string
  perfil: Perfil
}

export interface LoginResponse {
  token: string
  expiraEm: string
  usuario: Usuario
}

export interface Curso {
  id: string
  nome: string
  creditos: number
  disciplinaIds: string[]
}

export interface Disciplina {
  id: string
  codigo: string
  nome: string
  creditos: number
  valor: number
  cursoId: string
  cursoNome: string | null
  professorId: string | null
  professorNome: string | null
  status: StatusDisciplina
  inscritos: number | null
  vagas: number | null
}

export interface Curriculo {
  id: string
  semestre: string
  dataInicio: string
  dataFim: string
  statusPeriodo: StatusPeriodo
  periodoAberto: boolean
  disciplinas: Disciplina[]
}

export interface EncerramentoPeriodo {
  semestre: string
  disciplinasAtivas: string[]
  disciplinasCanceladas: string[]
}

export interface Matricula {
  id: string
  curriculoId: string
  semestre: string
  disciplinaId: string
  disciplinaCodigo: string | null
  disciplinaNome: string
  disciplinaStatus: StatusDisciplina | null
  professorNome: string | null
  tipo: TipoMatricula
  status: StatusMatricula
  dataMatricula: string
}

export interface AlunoMatriculado {
  matriculaId: string
  alunoId: string
  nome: string
  matricula: string
  email: string | null
  tipo: TipoMatricula
}

export interface ItemCobranca {
  disciplinaId: string
  codigo: string
  nome: string
  valor: number
}

export interface Cobranca {
  id: string
  semestre: string
  itens: ItemCobranca[]
  valorTotal: number
  atualizadaEm: string
}

export interface Aluno {
  id: string
  nome: string
  email: string | null
  login: string
  matricula: string
  cursoId: string
  cursoNome: string | null
}

export interface Professor {
  id: string
  nome: string
  email: string | null
  login: string
  departamento: string | null
}

// Corpos de requisição
export interface AlunoForm {
  nome: string
  email: string
  login: string
  senha: string
  matricula: string
  cursoId: string
}

export interface ProfessorForm {
  nome: string
  email: string
  login: string
  senha: string
  departamento: string
}

export interface CursoForm {
  nome: string
  creditos: number
}

export interface DisciplinaForm {
  codigo: string
  nome: string
  creditos: number
  valor: number
  cursoId: string
  professorId: string
}

export interface CurriculoForm {
  semestre: string
  disciplinaIds: string[]
  dataInicio: string
  dataFim: string
}
