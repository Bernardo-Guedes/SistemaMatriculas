import { useState, type FormEvent } from 'react'
import { Navigate, useNavigate } from 'react-router'
import { mensagemDeErro } from '../api/client'
import { useAuth } from '../auth/auth-context'
import { rotaInicial } from '../utils/rotas'
import { Alert, Button, Field, Input } from '../components/ui'

export function LoginPage() {
  const { usuario, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  if (usuario) return <Navigate to={rotaInicial[usuario.perfil]} replace />

  async function entrar(e: FormEvent) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    try {
      const logado = await login(form.login, form.senha)
      navigate(rotaInicial[logado.perfil], { replace: true })
    } catch (err) {
      setErro(mensagemDeErro(err))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-indigo-50 to-slate-100 px-4">
      <div className="w-full max-w-sm">
        <div className="mb-8 text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-indigo-600 text-xl font-bold text-white">
            SM
          </div>
          <h1 className="text-2xl font-semibold text-slate-900">Sistema de Matrículas</h1>
          <p className="mt-1 text-sm text-slate-500">Entre com seu usuário e senha</p>
        </div>

        <form onSubmit={entrar} className="flex flex-col gap-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          {erro && <Alert>{erro}</Alert>}
          <Field label="Usuário">
            <Input
              autoFocus
              required
              autoComplete="username"
              value={form.login}
              onChange={(e) => setForm({ ...form, login: e.target.value })}
            />
          </Field>
          <Field label="Senha">
            <Input
              required
              type="password"
              autoComplete="current-password"
              value={form.senha}
              onChange={(e) => setForm({ ...form, senha: e.target.value })}
            />
          </Field>
          <Button type="submit" disabled={enviando} className="mt-2">
            {enviando ? 'Entrando…' : 'Entrar'}
          </Button>
        </form>
      </div>
    </div>
  )
}
