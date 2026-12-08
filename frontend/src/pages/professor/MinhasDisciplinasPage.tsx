import { useEffect, useState } from 'react'
import { mensagemDeErro } from '../../api/client'
import { curriculoService, disciplinaService, professorService } from '../../api/services'
import { Alert, Badge, Card, Field, Loading, PageHeader, Select, Table, Td } from '../../components/ui'
import { useCarregar } from '../../hooks/useCarregar'
import type { AlunoMatriculado, Disciplina } from '../../types'
import { statusDisciplina, statusPeriodo, tipoMatricula } from '../../utils/formatar'

export function MinhasDisciplinasPage() {
  const curriculos = useCarregar(() => curriculoService.listar())
  const [curriculoId, setCurriculoId] = useState('')
  const [carregadas, setCarregadas] = useState<{ curriculoId: string; lista: Disciplina[] } | null>(null)
  const [selecionada, setSelecionada] = useState<Disciplina | null>(null)
  const [alunos, setAlunos] = useState<AlunoMatriculado[] | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  // Seleciona o currículo mais recente por padrão
  const idPadrao = curriculos.dados?.[0]?.id ?? ''
  const idAtual = curriculoId || idPadrao

  const disciplinas = carregadas?.curriculoId === idAtual ? carregadas.lista : null

  useEffect(() => {
    if (!idAtual) return
    let ativo = true
    professorService
      .minhasDisciplinas(idAtual)
      .then((lista) => ativo && setCarregadas({ curriculoId: idAtual, lista }))
      .catch((e: unknown) => ativo && setErro(mensagemDeErro(e)))
    return () => {
      ativo = false
    }
  }, [idAtual])

  async function verAlunos(d: Disciplina) {
    setSelecionada(d)
    setAlunos(null)
    try {
      setAlunos(await disciplinaService.alunos(d.id, idAtual))
    } catch (e) {
      setErro(mensagemDeErro(e))
    }
  }

  if (curriculos.carregando && !curriculos.dados) return <Loading />

  return (
    <>
      <PageHeader titulo="Minhas disciplinas" descricao="Consulte os alunos matriculados em cada disciplina." />
      {(erro || curriculos.erro) && <Alert onClose={() => setErro(null)}>{erro ?? curriculos.erro}</Alert>}

      {curriculos.dados && curriculos.dados.length === 0 ? (
        <Card>
          <p className="text-slate-600">Nenhum currículo foi gerado pela secretaria ainda.</p>
        </Card>
      ) : (
        <>
          <div className="mb-6 max-w-xs">
            <Field label="Semestre">
              <Select value={idAtual} onChange={(e) => {
                  setCurriculoId(e.target.value)
                  setSelecionada(null)
                  setAlunos(null)
                }}>
                {curriculos.dados?.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.semestre} — {statusPeriodo[c.statusPeriodo].rotulo}
                  </option>
                ))}
              </Select>
            </Field>
          </div>

          <div className="grid gap-6 lg:grid-cols-2">
            <div>
              <h2 className="mb-3 text-lg font-semibold text-slate-800">Disciplinas</h2>
              {!disciplinas ? (
                <Loading />
              ) : disciplinas.length === 0 ? (
                <Card>
                  <p className="text-sm text-slate-600">Você não leciona disciplinas neste semestre.</p>
                </Card>
              ) : (
                <div className="flex flex-col gap-3">
                  {disciplinas.map((d) => (
                    <button
                      key={d.id}
                      onClick={() => void verAlunos(d)}
                      className={`rounded-xl border bg-white p-4 text-left shadow-sm transition hover:border-indigo-300 ${
                        selecionada?.id === d.id ? 'border-indigo-500 ring-2 ring-indigo-100' : 'border-slate-200'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <p className="font-medium text-slate-900">{d.nome}</p>
                          <p className="text-xs text-slate-500">{d.codigo}</p>
                        </div>
                        <Badge tom={statusDisciplina[d.status].tom}>{statusDisciplina[d.status].rotulo}</Badge>
                      </div>
                      <p className="mt-2 text-sm text-slate-600">{d.inscritos ?? 0} aluno(s) matriculado(s)</p>
                    </button>
                  ))}
                </div>
              )}
            </div>

            <div>
              <h2 className="mb-3 text-lg font-semibold text-slate-800">
                {selecionada ? `Alunos de ${selecionada.nome}` : 'Alunos matriculados'}
              </h2>
              {!selecionada ? (
                <Card>
                  <p className="text-sm text-slate-500">Selecione uma disciplina para ver os alunos.</p>
                </Card>
              ) : !alunos ? (
                <Loading />
              ) : (
                <Table colunas={['Aluno', 'Matrícula', 'Tipo']} vazio={alunos.length === 0}>
                  {alunos.map((a) => (
                    <tr key={a.matriculaId}>
                      <Td>
                        <p className="font-medium text-slate-900">{a.nome}</p>
                        <p className="text-xs text-slate-500">{a.email}</p>
                      </Td>
                      <Td>{a.matricula}</Td>
                      <Td>{tipoMatricula[a.tipo]}</Td>
                    </tr>
                  ))}
                </Table>
              )}
            </div>
          </div>
        </>
      )}
    </>
  )
}
