import { useState, type FormEvent } from 'react'
import { cursoService } from '../../api/services'
import { Alert, Button, Card, Field, Input, Loading, PageHeader, Table, Td } from '../../components/ui'
import { useAcao } from '../../hooks/useAcao'
import { useCarregar } from '../../hooks/useCarregar'
import type { Curso, CursoForm } from '../../types'

const vazio: CursoForm = { nome: '', creditos: 0 }

export function CursosPage() {
  const { dados, carregando, erro, recarregar } = useCarregar(() => cursoService.listar())
  const { salvando, mensagem, setMensagem, executar } = useAcao()
  const [form, setForm] = useState<CursoForm>(vazio)
  const [editandoId, setEditandoId] = useState<string | null>(null)

  function editar(c: Curso) {
    setEditandoId(c.id)
    setForm({ nome: c.nome, creditos: c.creditos })
  }

  function limpar() {
    setEditandoId(null)
    setForm(vazio)
  }

  async function salvar(e: FormEvent) {
    e.preventDefault()
    const ok = await executar(
      () => (editandoId ? cursoService.atualizar(editandoId, form) : cursoService.criar(form)),
      editandoId ? 'Curso atualizado.' : 'Curso cadastrado.',
    )
    if (ok) {
      limpar()
      await recarregar()
    }
  }

  async function excluir(c: Curso) {
    if (!window.confirm(`Excluir o curso ${c.nome}?`)) return
    if (await executar(() => cursoService.excluir(c.id), 'Curso excluído.')) await recarregar()
  }

  return (
    <>
      <PageHeader titulo="Cursos" descricao="Cada curso tem um nome, um número de créditos e é constituído por disciplinas." />
      {(mensagem || erro) && (
        <Alert tom={mensagem?.tom ?? 'perigo'} onClose={() => setMensagem(null)}>
          {mensagem?.texto ?? erro}
        </Alert>
      )}

      <Card className="mb-6">
        <form onSubmit={salvar} className="grid gap-4 sm:grid-cols-[1fr_160px_auto] sm:items-end">
          <Field label="Nome">
            <Input required value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
          </Field>
          <Field label="Créditos">
            <Input
              required
              type="number"
              min={1}
              value={form.creditos || ''}
              onChange={(e) => setForm({ ...form, creditos: Number(e.target.value) })}
            />
          </Field>
          <div className="flex gap-2">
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
        <Table colunas={['Nome', 'Créditos', 'Disciplinas', '']} vazio={!dados?.length}>
          {dados?.map((c) => (
            <tr key={c.id}>
              <Td className="font-medium text-slate-900">{c.nome}</Td>
              <Td>{c.creditos}</Td>
              <Td>{c.disciplinaIds.length}</Td>
              <Td className="text-right whitespace-nowrap">
                <Button variante="fantasma" onClick={() => editar(c)}>
                  Editar
                </Button>
                <Button variante="fantasma" className="text-rose-600" onClick={() => void excluir(c)}>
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
