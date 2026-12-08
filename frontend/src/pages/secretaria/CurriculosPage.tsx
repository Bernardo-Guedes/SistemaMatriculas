import { useState, type FormEvent } from 'react'
import { curriculoService, disciplinaService } from '../../api/services'
import { Alert, Badge, Button, Card, Field, Input, Loading, PageHeader } from '../../components/ui'
import { useAcao } from '../../hooks/useAcao'
import { useCarregar } from '../../hooks/useCarregar'
import type { Curriculo, CurriculoForm, EncerramentoPeriodo } from '../../types'
import { formatarData, statusDisciplina, statusPeriodo } from '../../utils/formatar'

const vazio: CurriculoForm = { semestre: '', disciplinaIds: [], dataInicio: '', dataFim: '' }

export function CurriculosPage() {
  const { dados, carregando, erro, recarregar } = useCarregar(async () => {
    const [curriculos, disciplinas] = await Promise.all([curriculoService.listar(), disciplinaService.listar()])
    return { curriculos, disciplinas }
  })
  const { salvando, mensagem, setMensagem, executar } = useAcao()
  const [form, setForm] = useState<CurriculoForm>(vazio)
  const [editandoId, setEditandoId] = useState<string | null>(null)
  const [mostrarForm, setMostrarForm] = useState(false)
  const [resultado, setResultado] = useState<EncerramentoPeriodo | null>(null)

  function novo() {
    setEditandoId(null)
    setForm(vazio)
    setMostrarForm(true)
  }

  function editar(c: Curriculo) {
    setEditandoId(c.id)
    setForm({
      semestre: c.semestre,
      dataInicio: c.dataInicio,
      dataFim: c.dataFim,
      disciplinaIds: c.disciplinas.map((d) => d.id),
    })
    setMostrarForm(true)
  }

  function fechar() {
    setMostrarForm(false)
    setEditandoId(null)
    setForm(vazio)
  }

  function alternarDisciplina(id: string) {
    setForm((f) => ({
      ...f,
      disciplinaIds: f.disciplinaIds.includes(id) ? f.disciplinaIds.filter((x) => x !== id) : [...f.disciplinaIds, id],
    }))
  }

  async function salvar(e: FormEvent) {
    e.preventDefault()
    const ok = await executar(
      () => (editandoId ? curriculoService.atualizar(editandoId, form) : curriculoService.gerar(form)),
      editandoId ? 'Currículo atualizado.' : 'Currículo gerado.',
    )
    if (ok) {
      fechar()
      await recarregar()
    }
  }

  async function abrir(c: Curriculo) {
    if (!window.confirm(`Abrir o período de matrículas de ${c.semestre}?`)) return
    if (await executar(() => curriculoService.abrirPeriodo(c.id), `Período de ${c.semestre} aberto.`)) await recarregar()
  }

  async function encerrar(c: Curriculo) {
    if (
      !window.confirm(
        `Encerrar o período de ${c.semestre}? Disciplinas com menos de 3 alunos serão canceladas. Esta ação não pode ser desfeita.`,
      )
    )
      return
    let res: EncerramentoPeriodo | null = null
    const ok = await executar(async () => {
      res = await curriculoService.encerrarPeriodo(c.id)
    }, `Período de ${c.semestre} encerrado.`)
    if (ok) {
      setResultado(res)
      await recarregar()
    }
  }

  async function excluir(c: Curriculo) {
    if (!window.confirm(`Excluir o currículo de ${c.semestre}?`)) return
    if (await executar(() => curriculoService.excluir(c.id), 'Currículo excluído.')) await recarregar()
  }

  if (carregando && !dados) return <Loading />

  return (
    <>
      <PageHeader
        titulo="Currículos e períodos de matrícula"
        descricao="Gere o currículo do semestre, abra o período de matrículas e encerre-o ao final."
        acoes={!mostrarForm && <Button onClick={novo}>Gerar currículo</Button>}
      />

      {(mensagem || erro) && (
        <Alert tom={mensagem?.tom ?? 'perigo'} onClose={() => setMensagem(null)}>
          {mensagem?.texto ?? erro}
        </Alert>
      )}

      {resultado && (
        <Alert tom="info" onClose={() => setResultado(null)}>
          <p className="font-semibold">Resultado do encerramento — {resultado.semestre}</p>
          <p className="mt-1">
            <strong>Ativas ({resultado.disciplinasAtivas.length}):</strong>{' '}
            {resultado.disciplinasAtivas.join(', ') || 'nenhuma'}
          </p>
          <p>
            <strong>Canceladas ({resultado.disciplinasCanceladas.length}):</strong>{' '}
            {resultado.disciplinasCanceladas.join(', ') || 'nenhuma'}
          </p>
        </Alert>
      )}

      {mostrarForm && (
        <Card className="mb-6">
          <h2 className="mb-4 text-lg font-semibold text-slate-800">
            {editandoId ? 'Editar currículo' : 'Novo currículo'}
          </h2>
          <form onSubmit={salvar} className="flex flex-col gap-4">
            <div className="grid gap-4 sm:grid-cols-3">
              <Field label="Semestre" dica="Ex.: 2027/1">
                <Input required value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} />
              </Field>
              <Field label="Início das matrículas">
                <Input
                  required
                  type="date"
                  value={form.dataInicio}
                  onChange={(e) => setForm({ ...form, dataInicio: e.target.value })}
                />
              </Field>
              <Field label="Fim das matrículas">
                <Input
                  required
                  type="date"
                  value={form.dataFim}
                  onChange={(e) => setForm({ ...form, dataFim: e.target.value })}
                />
              </Field>
            </div>

            <div>
              <p className="mb-2 text-sm font-medium text-slate-700">
                Disciplinas ofertadas ({form.disciplinaIds.length} selecionadas)
              </p>
              <div className="grid max-h-72 gap-2 overflow-y-auto rounded-lg border border-slate-200 p-3 sm:grid-cols-2">
                {dados?.disciplinas.map((d) => (
                  <label key={d.id} className="flex cursor-pointer items-center gap-2 rounded-md px-2 py-1 text-sm hover:bg-slate-50">
                    <input
                      type="checkbox"
                      className="accent-indigo-600"
                      checked={form.disciplinaIds.includes(d.id)}
                      onChange={() => alternarDisciplina(d.id)}
                    />
                    <span className="text-xs text-slate-400">{d.codigo}</span>
                    <span className="text-slate-700">{d.nome}</span>
                  </label>
                ))}
              </div>
            </div>

            <div className="flex gap-2">
              <Button type="submit" disabled={salvando || form.disciplinaIds.length === 0}>
                {editandoId ? 'Salvar' : 'Gerar currículo'}
              </Button>
              <Button type="button" variante="fantasma" onClick={fechar}>
                Cancelar
              </Button>
            </div>
          </form>
        </Card>
      )}

      {dados?.curriculos.length === 0 ? (
        <Card>
          <p className="text-slate-600">Nenhum currículo gerado ainda.</p>
        </Card>
      ) : (
        <div className="flex flex-col gap-4">
          {dados?.curriculos.map((c) => (
            <Card key={c.id}>
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <div className="flex items-center gap-3">
                    <h2 className="text-lg font-semibold text-slate-900">{c.semestre}</h2>
                    <Badge tom={statusPeriodo[c.statusPeriodo].tom}>{statusPeriodo[c.statusPeriodo].rotulo}</Badge>
                  </div>
                  <p className="mt-1 text-sm text-slate-500">
                    Matrículas de {formatarData(c.dataInicio)} a {formatarData(c.dataFim)}
                  </p>
                </div>
                <div className="flex gap-2">
                  {c.statusPeriodo === 'PLANEJADO' && (
                    <>
                      <Button variante="fantasma" onClick={() => editar(c)} disabled={salvando}>
                        Editar
                      </Button>
                      <Button variante="fantasma" className="text-rose-600" onClick={() => void excluir(c)} disabled={salvando}>
                        Excluir
                      </Button>
                      <Button onClick={() => void abrir(c)} disabled={salvando}>
                        Abrir período
                      </Button>
                    </>
                  )}
                  {c.statusPeriodo === 'ABERTO' && (
                    <Button variante="perigo" onClick={() => void encerrar(c)} disabled={salvando}>
                      Encerrar período
                    </Button>
                  )}
                </div>
              </div>

              <div className="mt-4 grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
                {c.disciplinas.map((d) => (
                  <div key={d.id} className="rounded-lg border border-slate-100 bg-slate-50 px-3 py-2">
                    <div className="flex items-start justify-between gap-2">
                      <p className="text-sm font-medium text-slate-800">{d.nome}</p>
                      <Badge tom={statusDisciplina[d.status].tom}>{statusDisciplina[d.status].rotulo}</Badge>
                    </div>
                    <p className="mt-1 text-xs text-slate-500">
                      {d.codigo} · {d.professorNome ?? 'sem professor'} · {d.inscritos ?? 0}/60 inscritos
                    </p>
                  </div>
                ))}
              </div>
            </Card>
          ))}
        </div>
      )}
    </>
  )
}
