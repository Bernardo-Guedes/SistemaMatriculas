import { useState } from 'react'
import { mensagemDeErro } from '../../api/client'
import { curriculoService, matriculaService } from '../../api/services'
import { Alert, Badge, Button, Card, Loading, PageHeader, Table, Td } from '../../components/ui'
import { useCarregar } from '../../hooks/useCarregar'
import type { Matricula, TipoMatricula } from '../../types'
import {
  formatarData,
  formatarDataHora,
  formatarMoeda,
  statusDisciplina,
  statusMatricula,
  tipoMatricula,
} from '../../utils/formatar'

const LIMITES: Record<TipoMatricula, number> = { OBRIGATORIA: 4, OPTATIVA: 2 }

export function MatriculaPage() {
  const { dados, carregando, erro, recarregar } = useCarregar(async () => {
    const [curriculo, matriculas] = await Promise.all([curriculoService.vigente(), matriculaService.minhas()])
    return { curriculo: curriculo ?? null, matriculas }
  })
  const [mensagem, setMensagem] = useState<{ tom: 'sucesso' | 'perigo'; texto: string } | null>(null)
  const [processando, setProcessando] = useState<string | null>(null)

  if (carregando && !dados) return <Loading />
  if (!dados) return <Alert>{erro}</Alert>

  const { curriculo, matriculas } = dados
  const ativasNoSemestre = curriculo
    ? matriculas.filter((m) => m.curriculoId === curriculo.id && m.status === 'ATIVA')
    : []
  const porDisciplina = new Map<string, Matricula>(ativasNoSemestre.map((m) => [m.disciplinaId, m]))
  const contagem = (tipo: TipoMatricula) => ativasNoSemestre.filter((m) => m.tipo === tipo).length

  async function executar(chave: string, acao: () => Promise<unknown>, sucesso: string) {
    setProcessando(chave)
    setMensagem(null)
    try {
      await acao()
      setMensagem({ tom: 'sucesso', texto: sucesso })
      await recarregar()
    } catch (e) {
      setMensagem({ tom: 'perigo', texto: mensagemDeErro(e) })
    } finally {
      setProcessando(null)
    }
  }

  return (
    <>
      <PageHeader
        titulo="Matrícula"
        descricao="Escolha até 4 disciplinas obrigatórias (1ª opção) e até 2 optativas."
      />

      {erro && <Alert>{erro}</Alert>}
      {mensagem && (
        <Alert tom={mensagem.tom} onClose={() => setMensagem(null)}>
          {mensagem.texto}
        </Alert>
      )}

      {!curriculo ? (
        <Card>
          <p className="text-slate-600">Não há período de matrículas aberto no momento.</p>
        </Card>
      ) : (
        <>
          <div className="mb-6 grid gap-4 sm:grid-cols-3">
            <Card>
              <p className="text-xs font-semibold text-slate-500 uppercase">Semestre</p>
              <p className="mt-1 text-xl font-semibold text-slate-900">{curriculo.semestre}</p>
              <p className="mt-1 text-sm text-slate-500">
                {formatarData(curriculo.dataInicio)} a {formatarData(curriculo.dataFim)}
              </p>
            </Card>
            {(['OBRIGATORIA', 'OPTATIVA'] as const).map((tipo) => (
              <Card key={tipo}>
                <p className="text-xs font-semibold text-slate-500 uppercase">{tipoMatricula[tipo]}</p>
                <p className="mt-1 text-xl font-semibold text-slate-900">
                  {contagem(tipo)} <span className="text-base font-normal text-slate-400">/ {LIMITES[tipo]}</span>
                </p>
                <div className="mt-2 h-1.5 rounded-full bg-slate-100">
                  <div
                    className="h-1.5 rounded-full bg-indigo-500"
                    style={{ width: `${(contagem(tipo) / LIMITES[tipo]) * 100}%` }}
                  />
                </div>
              </Card>
            ))}
          </div>

          {!curriculo.periodoAberto && (
            <Alert tom="aviso">Hoje está fora das datas do período de matrículas.</Alert>
          )}

          <h2 className="mb-3 text-lg font-semibold text-slate-800">Disciplinas ofertadas</h2>
          <Table
            colunas={['Disciplina', 'Professor', 'Créditos', 'Valor', 'Inscritos', 'Situação', '']}
            vazio={curriculo.disciplinas.length === 0}
          >
            {curriculo.disciplinas.map((d) => {
              const minha = porDisciplina.get(d.id)
              const ocupado = processando !== null
              return (
                <tr key={d.id}>
                  <Td>
                    <p className="font-medium text-slate-900">{d.nome}</p>
                    <p className="text-xs text-slate-500">{d.codigo}</p>
                  </Td>
                  <Td>{d.professorNome ?? '-'}</Td>
                  <Td>{d.creditos}</Td>
                  <Td>{formatarMoeda(d.valor)}</Td>
                  <Td>{d.inscritos ?? 0} / 60</Td>
                  <Td>
                    <Badge tom={statusDisciplina[d.status].tom}>{statusDisciplina[d.status].rotulo}</Badge>
                  </Td>
                  <Td className="text-right whitespace-nowrap">
                    {minha ? (
                      <div className="flex items-center justify-end gap-2">
                        <Badge tom="sucesso">{minha.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</Badge>
                        <Button
                          variante="secundario"
                          disabled={ocupado || !curriculo.periodoAberto}
                          onClick={() =>
                            void executar(minha.id, () => matriculaService.cancelar(minha.id), `Matrícula em ${d.nome} cancelada.`)
                          }
                        >
                          Cancelar
                        </Button>
                      </div>
                    ) : (
                      <div className="flex justify-end gap-2">
                        {(['OBRIGATORIA', 'OPTATIVA'] as const).map((tipo) => (
                          <Button
                            key={tipo}
                            variante={tipo === 'OBRIGATORIA' ? 'primario' : 'secundario'}
                            disabled={
                              ocupado ||
                              !curriculo.periodoAberto ||
                              d.status !== 'ABERTA' ||
                              contagem(tipo) >= LIMITES[tipo]
                            }
                            onClick={() =>
                              void executar(
                                d.id + tipo,
                                () => matriculaService.matricular(d.id, tipo),
                                `Matrícula em ${d.nome} realizada. O sistema de cobranças foi notificado.`,
                              )
                            }
                          >
                            {tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}
                          </Button>
                        ))}
                      </div>
                    )}
                  </Td>
                </tr>
              )
            })}
          </Table>
        </>
      )}

      <h2 className="mt-10 mb-3 text-lg font-semibold text-slate-800">Histórico de matrículas</h2>
      <Table colunas={['Semestre', 'Disciplina', 'Tipo', 'Situação', 'Data']} vazio={matriculas.length === 0}>
        {matriculas.map((m) => (
          <tr key={m.id}>
            <Td>{m.semestre}</Td>
            <Td>
              {m.disciplinaNome} <span className="text-xs text-slate-400">{m.disciplinaCodigo}</span>
            </Td>
            <Td>{tipoMatricula[m.tipo]}</Td>
            <Td>
              <Badge tom={statusMatricula[m.status].tom}>{statusMatricula[m.status].rotulo}</Badge>
            </Td>
            <Td>{formatarDataHora(m.dataMatricula)}</Td>
          </tr>
        ))}
      </Table>
    </>
  )
}
