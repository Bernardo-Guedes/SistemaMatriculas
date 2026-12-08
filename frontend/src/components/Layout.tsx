import { NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/auth-context'
import type { Perfil } from '../types'

const menus: Record<Perfil, { para: string; rotulo: string }[]> = {
  ALUNO: [
    { para: '/aluno/matricula', rotulo: 'Matrícula' },
    { para: '/aluno/cobrancas', rotulo: 'Cobranças' },
  ],
  PROFESSOR: [{ para: '/professor/disciplinas', rotulo: 'Minhas disciplinas' }],
  SECRETARIA: [
    { para: '/secretaria/curriculos', rotulo: 'Currículos e períodos' },
    { para: '/secretaria/disciplinas', rotulo: 'Disciplinas' },
    { para: '/secretaria/cursos', rotulo: 'Cursos' },
    { para: '/secretaria/professores', rotulo: 'Professores' },
    { para: '/secretaria/alunos', rotulo: 'Alunos' },
  ],
}

const nomesPerfil: Record<Perfil, string> = {
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
}

export function Layout() {
  const { usuario, logout } = useAuth()
  if (!usuario) return null

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-6 py-3">
          <div className="flex items-center gap-8">
            <span className="text-lg font-semibold text-indigo-700">Sistema de Matrículas</span>
            <nav className="flex flex-wrap gap-1">
              {menus[usuario.perfil].map((item) => (
                <NavLink
                  key={item.para}
                  to={item.para}
                  className={({ isActive }) =>
                    `rounded-lg px-3 py-1.5 text-sm font-medium transition-colors ${
                      isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 hover:bg-slate-100'
                    }`
                  }
                >
                  {item.rotulo}
                </NavLink>
              ))}
            </nav>
          </div>
          <div className="flex items-center gap-4 text-sm">
            <div className="text-right">
              <p className="font-medium text-slate-800">{usuario.nome}</p>
              <p className="text-xs text-slate-500">{nomesPerfil[usuario.perfil]}</p>
            </div>
            <button
              onClick={() => void logout()}
              className="rounded-lg px-3 py-1.5 text-slate-600 ring-1 ring-slate-300 hover:bg-slate-50"
            >
              Sair
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-6 py-8">
        <Outlet />
      </main>
    </div>
  )
}
