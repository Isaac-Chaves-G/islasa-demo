import { useCallback, useEffect, useRef, useState } from 'react'
import type { ActivityMessage } from '@/types'
import { useAppSelector } from './useAppDispatch'

function getWebSocketUrl(token: string): string {
  const base = import.meta.env.VITE_WS_URL
  const params = `token=${encodeURIComponent(token)}`
  if (base) {
    return `${base}${base.includes('?') ? '&' : '?'}${params}`
  }
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.host
  return `${protocol}//${host}/ws/activity?${params}`
}

export function useWebSocket(enabled: boolean) {
  const token = useAppSelector((state) => state.auth.token)
  const [messages, setMessages] = useState<ActivityMessage[]>([])
  const [connected, setConnected] = useState(false)
  const socketRef = useRef<WebSocket | null>(null)

  const connect = useCallback(() => {
    if (!enabled || !token || socketRef.current?.readyState === WebSocket.OPEN) {
      return
    }

    const socket = new WebSocket(getWebSocketUrl(token))
    socketRef.current = socket

    socket.onopen = () => {
      setConnected(true)
    }

    socket.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data as string) as ActivityMessage
        setMessages((prev) => [data, ...prev].slice(0, 20))
      } catch {
        // ignore malformed payloads
      }
    }

    socket.onclose = () => {
      setConnected(false)
    }

    socket.onerror = () => {
      setConnected(false)
    }
  }, [enabled, token])

  useEffect(() => {
    if (!enabled || !token) {
      return undefined
    }

    connect()

    return () => {
      socketRef.current?.close()
      socketRef.current = null
    }
  }, [enabled, token, connect])

  return { messages, connected, reconnect: connect }
}
