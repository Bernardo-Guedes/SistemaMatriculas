import { useState } from 'react'
import { mensagemDeErro } from '../api/client'

export type Mensagem = { tom: 'sucesso' | 'perigo'; texto: string }

/** Executa uma ação (salvar, excluir…) controlando "salvando" e a mensagem de sucesso/erro. */
export function useAcao() {
  const [salvando, setSalvando] = useState(false)
  const [mensagem, setMensagem] = useState<Mensagem | null>(null)

  async function executar(acao: () => Promise<unknown>, sucesso: string): Promise<boolean> {
    setSalvando(true)
    setMensagem(null)
    try {
      await acao()
      setMensagem({ tom: 'sucesso', texto: sucesso })
      return true
    } catch (e) {
      setMensagem({ tom: 'perigo', texto: mensagemDeErro(e) })
      return false
    } finally {
      setSalvando(false)
    }
  }

  return { salvando, mensagem, setMensagem, executar }
}
