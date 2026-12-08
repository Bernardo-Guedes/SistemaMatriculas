import { useState, type FormEvent } from 'react'
import { cursoService, disciplinaService, professorService } from '../../api/services'
import { Alert, Badge, Button, Card, Field, Input, Loading, PageHeader, Select, Table, Td } from '../../components/ui'
import { useAcao } from '../../hooks/useAcao'
import { useCarregar } from '../../hooks/useCarregar'
import type { Disciplina, DisciplinaForm } from '../../types'
import { formatarMoeda, statusDisciplina } from '../../utils/formatar'

const vazio: DisciplinaForm = { codigo: '', nome: '', creditos: 0, valor: 0, cursoId: '', professorId: '' }

export function DisciplinasPage() {
  const { dados, carregando, erro, recarregar } = useCarregar(async () => {
    const [disciplinas, cursos, professores] = await Promise.all([
      disciplinaService.listar(),
      cursoService.listar(),
      professorService.listar(),
    ])
    return { disciplinas, cursos, professores }
  })
  const { salvando, mensagem, setMensagem, executar } = useAcao()
  const [form, setForm] = useState<DisciplinaForm>(vazio)
  const [editandoId, setEditandoId] = useState<string | null>(null)

  function editar(d: Disciplina) {
    setEditandoId(d.id)
    setForm({
      codigo: d.codigo,
      nome: d.nome,
      creditos: d.creditos,
      valor: d.valor,
      cursoId: d.cursoId,
      professorId: d.professorId ?? '',
    })
  }

  function limpar() {
    setEditandoId(null)
    setForm(vazio)
  }

  async function salvar(e: FormEvent) {
    e.preventDefault()
    const ok = await executar(
      () => (editandoId ? disciplinaService.atualizar(editandoId, form) : disciplinaService.criar(form)),
      editandoId ? 'Disciplina atualizada.' : 'Disciplina cadastrada.',
    )
    if (ok) {
      limpar()
      await recarregar()
    }
  }

  async function excluir(d: Disciplina) {
    if (!window.confirm(`Excluir a disciplina ${d.nome}?`)) return
    if (await executar(() => disciplinaService.excluir(d.id), 'Disciplina excluída.')) await recarregar()
  }

  return (
    <>
      <PageHeader titulo="Disciplinas" descricao="Mínimo de 3 e máximo de 60 alunos por disciplina." />
      {(mensagem || erro) && (
        <Alert tom={mensagem?.tom ?? 'perigo'} onClose={() => setMensagem(null)}>
          {mensagem?.texto ?? erro}
        </Alert>
      )}

      <Card className="mb-6">
        <form onSubmit={salvar} className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          <Field label="Código">
            <Input required value={form.codigo} onChange={(e) => setForm({ ...form, codigo: e.target.value })} />
          </Field>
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
          <Field label="Valor (R$)">
            <Input
              required
              type="number"
              min={0}
              step="0.01"
              value={form.valor || ''}
              onChange={(e) => setForm({ ...form, valor: Number(e.target.value) })}
            />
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
          <Field label="Professor">
            <Select value={form.professorId} onChange={(e) => setForm({ ...form, professorId: e.target.value })}>
              <option value="">(sem professor)</option>
              {dados?.professores.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nome}
                </option>
              ))}
            </Select>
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
        <Table
          colunas={['Disciplina', 'Curso', 'Professor', 'Créditos', 'Valor', 'Situação', '']}
          vazio={!dados?.disciplinas.length}
        >
          {dados?.disciplinas.map((d) => (
            <tr key={d.id}>
              <Td>
                <p className="font-medium text-slate-900">{d.nome}</p>
                <p className="text-xs text-slate-500">{d.codigo}</p>
              </Td>
              <Td>{d.cursoNome ?? '-'}</Td>
              <Td>{d.professorNome ?? '-'}</Td>
              <Td>{d.creditos}</Td>
              <Td>{formatarMoeda(d.valor)}</Td>
              <Td>
                <Badge tom={statusDisciplina[d.status].tom}>{statusDisciplina[d.status].rotulo}</Badge>
              </Td>
              <Td className="text-right whitespace-nowrap">
                <Button variante="fantasma" onClick={() => editar(d)}>
                  Editar
                </Button>
                <Button variante="fantasma" className="text-rose-600" onClick={() => void excluir(d)}>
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
