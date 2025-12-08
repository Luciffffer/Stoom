import { type PropsWithChildren } from 'react';
import { useWebSocketClient } from '@/context/websockets/use-web-socket-client.ts'; // Your original hook
import { WebSocketContext } from './web-socket-context';

export default function WebSocketContextProvider({
  children,
}: PropsWithChildren) {
  const { isConnected, subscribe, publish, disconnect } =
    useWebSocketClient(true); // pass true to enable logging

  return (
    <WebSocketContext.Provider
      value={{
        isConnected,
        subscribe,
        publish,
        disconnect,
      }}
    >
      {children}
    </WebSocketContext.Provider>
  );
}
