import { api } from './client'
import type {
  Aluno,
  AlunoForm,
  AlunoMatriculado,
  Cobranca,
  Curriculo,
  CurriculoForm,
  Curso,
  CursoForm,
  Disciplina,
  DisciplinaForm,
  EncerramentoPeriodo,
  LoginResponse,
  Matricula,
  Professor,
  ProfessorForm,
  TipoMatricula,
  Usuario,
} from '../types'

export const authService = {
  login: (login: string, senha: string) => api.post<LoginResponse>('/api/auth/login', { login, senha }),
  me: () => api.get<Usuario>('/api/auth/me'),
  logout: () => api.post<void>('/api/auth/logout'),
}

export const alunoService = {
  listar: () => api.get<Aluno[]>('/api/alunos'),
  criar: (dados: AlunoForm) => api.post<Aluno>('/api/alunos', dados),
  atualizar: (id: string, dados: AlunoForm) => api.put<Aluno>(`/api/alunos/${id}`, dados),
  excluir: (id: string) => api.delete(`/api/alunos/${id}`),
}

export const professorService = {
  listar: () => api.get<Professor[]>('/api/professores'),
  criar: (dados: ProfessorForm) => api.post<Professor>('/api/professores', dados),
  atualizar: (id: string, dados: ProfessorForm) => api.put<Professor>(`/api/professores/${id}`, dados),
  excluir: (id: string) => api.delete(`/api/professores/${id}`),
  minhasDisciplinas: (curriculoId: string) =>
    api.get<Disciplina[]>(`/api/professores/me/disciplinas?curriculoId=${encodeURIComponent(curriculoId)}`),
}

export const cursoService = {
  listar: () => api.get<Curso[]>('/api/cursos'),
  criar: (dados: CursoForm) => api.post<Curso>('/api/cursos', dados),
  atualizar: (id: string, dados: CursoForm) => api.put<Curso>(`/api/cursos/${id}`, dados),
  excluir: (id: string) => api.delete(`/api/cursos/${id}`),
}

export const disciplinaService = {
  listar: () => api.get<Disciplina[]>('/api/disciplinas'),
  criar: (dados: DisciplinaForm) => api.post<Disciplina>('/api/disciplinas', dados),
  atualizar: (id: string, dados: DisciplinaForm) => api.put<Disciplina>(`/api/disciplinas/${id}`, dados),
  excluir: (id: string) => api.delete(`/api/disciplinas/${id}`),
  alunos: (id: string, curriculoId: string) =>
    api.get<AlunoMatriculado[]>(`/api/disciplinas/${id}/alunos?curriculoId=${encodeURIComponent(curriculoId)}`),
}

export const curriculoService = {
  listar: () => api.get<Curriculo[]>('/api/curriculos'),
  vigente: () => api.get<Curriculo | undefined>('/api/curriculos/vigente'),
  gerar: (dados: CurriculoForm) => api.post<Curriculo>('/api/curriculos', dados),
  atualizar: (id: string, dados: CurriculoForm) => api.put<Curriculo>(`/api/curriculos/${id}`, dados),
  excluir: (id: string) => api.delete(`/api/curriculos/${id}`),
  abrirPeriodo: (id: string) => api.post<Curriculo>(`/api/curriculos/${id}/abrir-periodo`),
  encerrarPeriodo: (id: string) => api.post<EncerramentoPeriodo>(`/api/curriculos/${id}/encerrar-periodo`),
}

export const matriculaService = {
  minhas: () => api.get<Matricula[]>('/api/matriculas/minhas'),
  matricular: (disciplinaId: string, tipo: TipoMatricula) =>
    api.post<Matricula>('/api/matriculas', { disciplinaId, tipo }),
  cancelar: (id: string) => api.patch<Matricula>(`/api/matriculas/${id}/cancelar`),
}

export const cobrancaService = {
  minhas: () => api.get<Cobranca[]>('/api/cobrancas/minhas'),
}
