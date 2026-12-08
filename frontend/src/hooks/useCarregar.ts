import { useCallback, useEffect, useRef, useState } from 'react'
import { mensagemDeErro } from '../api/client'

interface Estado<T> {
  dados: T | null
  carregando: boolean
  erro: string | null
}

/** Executa uma busca ao montar o componente e expõe dados, estado de carregamento, erro e recarregar(). */
export function useCarregar<T>(buscar: () => Promise<T>) {
  const buscarRef = useRef(buscar)
  const [estado, setEstado] = useState<Estado<T>>({ dados: null, carregando: true, erro: null })

  useEffect(() => {
    let ativo = true
    buscarRef
      .current()
      .then((dados) => ativo && setEstado({ dados, carregando: false, erro: null }))
      .catch((e: unknown) => ativo && setEstado({ dados: null, carregando: false, erro: mensagemDeErro(e) }))
    return () => {
      ativo = false
    }
  }, [])

  const recarregar = useCallback(async () => {
    setEstado((s) => ({ ...s, carregando: true, erro: null }))
    try {
      const dados = await buscarRef.current()
      setEstado({ dados, carregando: false, erro: null })
    } catch (e) {
      setEstado((s) => ({ ...s, carregando: false, erro: mensagemDeErro(e) }))
    }
  }, [])

  return { ...estado, recarregar }
}
