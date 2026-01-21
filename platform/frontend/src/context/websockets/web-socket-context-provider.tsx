import { type PropsWithChildren } from 'react';
import { useWebSocketClient } from '@/context/websockets/use-web-socket-client.ts'; // Your original hook
import { WebSocketContext } from './web-socket-context';

const isDevelopment = process.env.NODE_ENV === 'development';

export default function WebSocketContextProvider({
  children,
}: PropsWithChildren) {
  const { isConnected, subscribe, publish, disconnect } =
    useWebSocketClient(isDevelopment); // pass true to enable logging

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
