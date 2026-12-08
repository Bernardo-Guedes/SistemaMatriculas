import { Navigate, Route, Routes } from 'react-router'
import { useAuth } from './auth/auth-context'
import { Layout } from './components/Layout'
import { ProtectedRoute } from './components/ProtectedRoute'
import { rotaInicial } from './utils/rotas'
import { Loading } from './components/ui'
import { LoginPage } from './pages/LoginPage'
import { CobrancasPage } from './pages/aluno/CobrancasPage'
import { MatriculaPage } from './pages/aluno/MatriculaPage'
import { MinhasDisciplinasPage } from './pages/professor/MinhasDisciplinasPage'
import { AlunosPage } from './pages/secretaria/AlunosPage'
import { CurriculosPage } from './pages/secretaria/CurriculosPage'
import { CursosPage } from './pages/secretaria/CursosPage'
import { DisciplinasPage } from './pages/secretaria/DisciplinasPage'
import { ProfessoresPage } from './pages/secretaria/ProfessoresPage'

function Inicio() {
  const { usuario, carregando } = useAuth()
  if (carregando) return <Loading />
  return <Navigate to={usuario ? rotaInicial[usuario.perfil] : '/login'} replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route element={<ProtectedRoute perfis={['ALUNO']} />}>
            <Route path="/aluno/matricula" element={<MatriculaPage />} />
            <Route path="/aluno/cobrancas" element={<CobrancasPage />} />
          </Route>

          <Route element={<ProtectedRoute perfis={['PROFESSOR']} />}>
            <Route path="/professor/disciplinas" element={<MinhasDisciplinasPage />} />
          </Route>

          <Route element={<ProtectedRoute perfis={['SECRETARIA']} />}>
            <Route path="/secretaria/curriculos" element={<CurriculosPage />} />
            <Route path="/secretaria/disciplinas" element={<DisciplinasPage />} />
            <Route path="/secretaria/cursos" element={<CursosPage />} />
            <Route path="/secretaria/professores" element={<ProfessoresPage />} />
            <Route path="/secretaria/alunos" element={<AlunosPage />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<Inicio />} />
    </Routes>
  )
}
