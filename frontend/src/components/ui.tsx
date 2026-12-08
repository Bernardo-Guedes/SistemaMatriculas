import type { ButtonHTMLAttributes, InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react'

type Variante = 'primario' | 'secundario' | 'perigo' | 'fantasma'

const estilosBotao: Record<Variante, string> = {
  primario: 'bg-indigo-600 text-white hover:bg-indigo-700 disabled:bg-indigo-300',
  secundario: 'bg-white text-slate-700 ring-1 ring-slate-300 hover:bg-slate-50 disabled:text-slate-400',
  perigo: 'bg-rose-600 text-white hover:bg-rose-700 disabled:bg-rose-300',
  fantasma: 'text-slate-600 hover:bg-slate-100 disabled:text-slate-300',
}

export function Button({
  variante = 'primario',
  className = '',
  ...props
}: ButtonHTMLAttributes<HTMLButtonElement> & { variante?: Variante }) {
  return (
    <button
      className={`inline-flex items-center justify-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition-colors disabled:cursor-not-allowed ${estilosBotao[variante]} ${className}`}
      {...props}
    />
  )
}

export function Field({ label, children, dica }: { label: string; children: ReactNode; dica?: string }) {
  return (
    <label className="flex flex-col gap-1.5 text-sm">
      <span className="font-medium text-slate-700">{label}</span>
      {children}
      {dica && <span className="text-xs text-slate-500">{dica}</span>}
    </label>
  )
}

const estiloCampo =
  'rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 outline-none transition focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200'

export function Input(props: InputHTMLAttributes<HTMLInputElement>) {
  return <input className={estiloCampo} {...props} />
}

export function Select(props: SelectHTMLAttributes<HTMLSelectElement>) {
  return <select className={estiloCampo} {...props} />
}

export function Card({ children, className = '' }: { children: ReactNode; className?: string }) {
  return <section className={`rounded-xl border border-slate-200 bg-white p-5 shadow-sm ${className}`}>{children}</section>
}

export function PageHeader({ titulo, descricao, acoes }: { titulo: string; descricao?: string; acoes?: ReactNode }) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div>
        <h1 className="text-2xl font-semibold text-slate-900">{titulo}</h1>
        {descricao && <p className="mt-1 text-sm text-slate-500">{descricao}</p>}
      </div>
      {acoes && <div className="flex gap-2">{acoes}</div>}
    </div>
  )
}

type Tom = 'neutro' | 'sucesso' | 'aviso' | 'perigo' | 'info'

const estilosTom: Record<Tom, string> = {
  neutro: 'bg-slate-100 text-slate-700',
  sucesso: 'bg-emerald-100 text-emerald-800',
  aviso: 'bg-amber-100 text-amber-800',
  perigo: 'bg-rose-100 text-rose-800',
  info: 'bg-indigo-100 text-indigo-800',
}

export function Badge({ tom = 'neutro', children }: { tom?: Tom; children: ReactNode }) {
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${estilosTom[tom]}`}>
      {children}
    </span>
  )
}

export function Alert({ tom = 'perigo', children, onClose }: { tom?: Tom; children: ReactNode; onClose?: () => void }) {
  return (
    <div className={`mb-4 flex items-start justify-between gap-4 rounded-lg px-4 py-3 text-sm ${estilosTom[tom]}`}>
      <div>{children}</div>
      {onClose && (
        <button onClick={onClose} className="font-semibold opacity-60 hover:opacity-100" aria-label="Fechar">
          ×
        </button>
      )}
    </div>
  )
}

export function Table({ colunas, children, vazio }: { colunas: string[]; children: ReactNode; vazio?: boolean }) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
      <table className="min-w-full divide-y divide-slate-200 text-sm">
        <thead className="bg-slate-50">
          <tr>
            {colunas.map((c) => (
              <th key={c} className="px-4 py-3 text-left text-xs font-semibold tracking-wide text-slate-500 uppercase">
                {c}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {vazio ? (
            <tr>
              <td colSpan={colunas.length} className="px-4 py-8 text-center text-slate-400">
                Nenhum registro encontrado
              </td>
            </tr>
          ) : (
            children
          )}
        </tbody>
      </table>
    </div>
  )
}

export function Td({ children, className = '' }: { children: ReactNode; className?: string }) {
  return <td className={`px-4 py-3 text-slate-700 ${className}`}>{children}</td>
}

export function Loading() {
  return <p className="py-10 text-center text-sm text-slate-400">Carregando…</p>
}
