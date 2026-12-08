import { useState, type FormEvent } from 'react'
import { alunoService, cursoService } from '../../api/services'
import { Alert, Button, Card, Field, Input, Loading, PageHeader, Select, Table, Td } from '../../components/ui'
import { useAcao } from '../../hooks/useAcao'
import { useCarregar } from '../../hooks/useCarregar'
import type { Aluno, AlunoForm } from '../../types'

const vazio: AlunoForm = { nome: '', email: '', login: '', senha: '', matricula: '', cursoId: '' }

export function AlunosPage() {
  const { dados, carregando, erro, recarregar } = useCarregar(async () => {
    const [alunos, cursos] = await Promise.all([alunoService.listar(), cursoService.listar()])
    return { alunos, cursos }
  })
  const { salvando, mensagem, setMensagem, executar } = useAcao()
  const [form, setForm] = useState<AlunoForm>(vazio)
  const [editandoId, setEditandoId] = useState<string | null>(null)

  function editar(a: Aluno) {
    setEditandoId(a.id)
    setForm({ nome: a.nome, email: a.email ?? '', login: a.login, senha: '', matricula: a.matricula, cursoId: a.cursoId })
  }

  function limpar() {
    setEditandoId(null)
    setForm(vazio)
  }

  async function salvar(e: FormEvent) {
    e.preventDefault()
    const ok = await executar(
      () => (editandoId ? alunoService.atualizar(editandoId, form) : alunoService.criar(form)),
      editandoId ? 'Aluno atualizado.' : 'Aluno cadastrado.',
    )
    if (ok) {
      limpar()
      await recarregar()
    }
  }

  async function excluir(a: Aluno) {
    if (!window.confirm(`Excluir o aluno ${a.nome}?`)) return
    if (await executar(() => alunoService.excluir(a.id), 'Aluno excluído.')) await recarregar()
  }

  return (
    <>
      <PageHeader titulo="Alunos" />
      {(mensagem || erro) && (
        <Alert tom={mensagem?.tom ?? 'perigo'} onClose={() => setMensagem(null)}>
          {mensagem?.texto ?? erro}
        </Alert>
      )}

      <Card className="mb-6">
        <form onSubmit={salvar} className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          <Field label="Nome">
            <Input required value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
          </Field>
          <Field label="E-mail">
            <Input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          </Field>
          <Field label="Nº de matrícula">
            <Input required value={form.matricula} onChange={(e) => setForm({ ...form, matricula: e.target.value })} />
          </Field>
          <Field label="Curso">
            <Select required value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })}>
              <option value="">Selecione…</option>
              {dados?.cursos.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nome}
                </option>
              ))}
            </Select>
          </Field>
          <Field label="Login">
            <Input required value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} />
          </Field>
          <Field label="Senha" dica={editandoId ? 'Deixe em branco para manter a senha atual' : undefined}>
            <Input
              type="password"
              required={!editandoId}
              value={form.senha}
              onChange={(e) => setForm({ ...form, senha: e.target.value })}
            />
          </Field>
          <div className="flex gap-2 lg:col-span-3">
            <Button type="submit" disabled={salvando}>
              {editandoId ? 'Salvar' : 'Cadastrar'}
            </Button>
            {editandoId && (
              <Button type="button" variante="fantasma" onClick={limpar}>
                Cancelar
              </Button>
            )}
          </div>
        </form>
      </Card>

      {carregando && !dados ? (
        <Loading />
      ) : (
        <Table colunas={['Nome', 'Matrícula', 'Curso', 'Login', '']} vazio={!dados?.alunos.length}>
          {dados?.alunos.map((a) => (
            <tr key={a.id}>
              <Td>
                <p className="font-medium text-slate-900">{a.nome}</p>
                <p className="text-xs text-slate-500">{a.email}</p>
              </Td>
              <Td>{a.matricula}</Td>
              <Td>{a.cursoNome ?? '-'}</Td>
              <Td>{a.login}</Td>
              <Td className="text-right whitespace-nowrap">
                <Button variante="fantasma" onClick={() => editar(a)}>
                  Editar
                </Button>
                <Button variante="fantasma" className="text-rose-600" onClick={() => void excluir(a)}>
                  Excluir
                </Button>
              </Td>
            </tr>
          ))}
        </Table>
      )}
    </>
  )
}
