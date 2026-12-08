import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { tokenStorage, UNAUTHORIZED_EVENT } from '../api/client'
import { authService } from '../api/services'
import type { Usuario } from '../types'
import { AuthContext, type AuthContextValue } from './auth-context'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(null)
  const [carregando, setCarregando] = useState(() => tokenStorage.get() !== null)

  // Ao abrir a página com um token salvo, valida o token no back-end
  useEffect(() => {
    if (!tokenStorage.get()) return
    authService
      .me()
      .then(setUsuario)
      .catch(() => tokenStorage.clear())
      .finally(() => setCarregando(false))
  }, [])

  // Token expirado em qualquer requisição -> volta para o login
  useEffect(() => {
    const aoExpirar = () => {
      tokenStorage.clear()
      setUsuario(null)
    }
    window.addEventListener(UNAUTHORIZED_EVENT, aoExpirar)
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, aoExpirar)
  }, [])

  const login = useCallback(async (login: string, senha: string) => {
    const resposta = await authService.login(login, senha)
    tokenStorage.set(resposta.token)
    setUsuario(resposta.usuario)
    return resposta.usuario
  }, [])

  const logout = useCallback(async () => {
    try {
      await authService.logout()
    } catch {
      // mesmo se falhar no servidor, encerra a sessão local
    }
    tokenStorage.clear()
    setUsuario(null)
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({ usuario, carregando, login, logout }),
    [usuario, carregando, login, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
