import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { copilotApi } from '@/api/endpoints'
import { CopilotSessionContext, type Exchange } from './session-context'

// The latest completed run of the conversation. Refused runs are sent too: the backend keeps the chain through
// them but never uses a refused question as context.
function latestRunId(exchanges: Exchange[]) {
  return exchanges.findLast((e) => e.status === 'done' && e.response)?.response?.runId
}

export function CopilotSessionProvider({ children }: { children: ReactNode }) {
  const [exchanges, setExchanges] = useState<Exchange[]>([])
  const current = useRef<Exchange[]>([])
  useEffect(() => {
    current.current = exchanges
  }, [exchanges])

  const ask = useCallback(async (question: string) => {
    const id = crypto.randomUUID()
    const previousRunId = latestRunId(current.current)
    setExchanges((list) => [...list, { id, question, status: 'pending' }])
    try {
      const response = await copilotApi.ask(previousRunId ? { question, previousRunId } : { question })
      setExchanges((list) => list.map((e) => (e.id === id ? { ...e, status: 'done', response } : e)))
    } catch (error) {
      setExchanges((list) => list.map((e) => (e.id === id ? { ...e, status: 'error', error } : e)))
    }
  }, [])

  const clear = useCallback(() => setExchanges([]), [])
  const busy = exchanges.some((e) => e.status === 'pending')
  const inConversation = latestRunId(exchanges) !== undefined
  const value = useMemo(() => ({ exchanges, busy, inConversation, ask, clear }), [exchanges, busy, inConversation, ask, clear])

  return <CopilotSessionContext.Provider value={value}>{children}</CopilotSessionContext.Provider>
}
