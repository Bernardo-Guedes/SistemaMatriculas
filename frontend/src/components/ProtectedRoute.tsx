import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../auth/auth-context'
import type { Perfil } from '../types'
import { Loading } from './ui'

/** Exige login; se "perfis" for informado, exige também um desses perfis. */
export function ProtectedRoute({ perfis }: { perfis?: Perfil[] }) {
  const { usuario, carregando } = useAuth()

  if (carregando) return <Loading />
  if (!usuario) return <Navigate to="/login" replace />
  if (perfis && !perfis.includes(usuario.perfil)) return <Navigate to="/" replace />
  return <Outlet />
}

