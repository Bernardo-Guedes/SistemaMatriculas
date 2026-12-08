import { useState, type FormEvent } from 'react'
import { professorService } from '../../api/services'
import { Alert, Button, Card, Field, Input, Loading, PageHeader, Table, Td } from '../../components/ui'
import { useAcao } from '../../hooks/useAcao'
import { useCarregar } from '../../hooks/useCarregar'
import type { Professor, ProfessorForm } from '../../types'

const vazio: ProfessorForm = { nome: '', email: '', login: '', senha: '', departamento: '' }

export function ProfessoresPage() {
  const { dados, carregando, erro, recarregar } = useCarregar(() => professorService.listar())
  const { salvando, mensagem, setMensagem, executar } = useAcao()
  const [form, setForm] = useState<ProfessorForm>(vazio)
  const [editandoId, setEditandoId] = useState<string | null>(null)

  function editar(p: Professor) {
    setEditandoId(p.id)
    setForm({ nome: p.nome, email: p.email ?? '', login: p.login, senha: '', departamento: p.departamento ?? '' })
  }

  function limpar() {
    setEditandoId(null)
    setForm(vazio)
  }

  async function salvar(e: FormEvent) {
    e.preventDefault()
    const ok = await executar(
      () => (editandoId ? professorService.atualizar(editandoId, form) : professorService.criar(form)),
      editandoId ? 'Professor atualizado.' : 'Professor cadastrado.',
    )
    if (ok) {
      limpar()
      await recarregar()
    }
  }

  async function excluir(p: Professor) {
    if (!window.confirm(`Excluir o professor ${p.nome}?`)) return
    if (await executar(() => professorService.excluir(p.id), 'Professor excluído.')) await recarregar()
  }

  return (
    <>
      <PageHeader titulo="Professores" />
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
          <Field label="Departamento">
            <Input value={form.departamento} onChange={(e) => setForm({ ...form, departamento: e.target.value })} />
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
          <div className="flex items-end gap-2">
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
        <Table colunas={['Nome', 'Login', 'E-mail', 'Departamento', '']} vazio={!dados?.length}>
          {dados?.map((p) => (
            <tr key={p.id}>
              <Td className="font-medium text-slate-900">{p.nome}</Td>
              <Td>{p.login}</Td>
              <Td>{p.email ?? '-'}</Td>
              <Td>{p.departamento ?? '-'}</Td>
              <Td className="text-right whitespace-nowrap">
                <Button variante="fantasma" onClick={() => editar(p)}>
                  Editar
                </Button>
                <Button variante="fantasma" className="text-rose-600" onClick={() => void excluir(p)}>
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
