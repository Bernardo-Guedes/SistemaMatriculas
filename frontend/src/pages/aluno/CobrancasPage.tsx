import { cobrancaService } from '../../api/services'
import { Alert, Card, Loading, PageHeader } from '../../components/ui'
import { useCarregar } from '../../hooks/useCarregar'
import { formatarDataHora, formatarMoeda } from '../../utils/formatar'

export function CobrancasPage() {
  const { dados, carregando, erro } = useCarregar(() => cobrancaService.minhas())

  return (
    <>
      <PageHeader
        titulo="Cobranças"
        descricao="Valores enviados ao sistema de cobranças a partir das suas matrículas em cada semestre."
      />
      {erro && <Alert>{erro}</Alert>}
      {carregando && !dados ? (
        <Loading />
      ) : dados && dados.length > 0 ? (
        <div className="flex flex-col gap-4">
          {dados.map((c) => (
            <Card key={c.id}>
              <div className="mb-4 flex flex-wrap items-baseline justify-between gap-2">
                <h2 className="text-lg font-semibold text-slate-900">Semestre {c.semestre}</h2>
                <p className="text-xs text-slate-500">Atualizada em {formatarDataHora(c.atualizadaEm)}</p>
              </div>
              {c.itens.length === 0 ? (
                <p className="text-sm text-slate-500">Nenhuma disciplina a cobrar neste semestre.</p>
              ) : (
                <ul className="divide-y divide-slate-100 text-sm">
                  {c.itens.map((i) => (
                    <li key={i.disciplinaId} className="flex justify-between py-2">
                      <span className="text-slate-700">
                        <span className="mr-2 text-xs text-slate-400">{i.codigo}</span>
                        {i.nome}
                      </span>
                      <span className="font-medium text-slate-900">{formatarMoeda(i.valor)}</span>
                    </li>
                  ))}
                </ul>
              )}
              <div className="mt-3 flex justify-between border-t border-slate-200 pt-3 font-semibold text-slate-900">
                <span>Total</span>
                <span>{formatarMoeda(c.valorTotal)}</span>
              </div>
            </Card>
          ))}
        </div>
      ) : (
        <Card>
          <p className="text-slate-600">Nenhuma cobrança registrada ainda.</p>
        </Card>
      )}
    </>
  )
}
