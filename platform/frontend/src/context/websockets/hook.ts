import { useContext } from 'react';
import {
  WebSocketContext,
  type WebSocketContextType,
} from '@/context/websockets/web-socket-context.tsx';

export function useWebSocket(): WebSocketContextType {
  const context = useContext(WebSocketContext);

  if (context === undefined) {
    throw new Error('useWebSocket must be used within a WebSocketContext.');
  }
  return context;
}
