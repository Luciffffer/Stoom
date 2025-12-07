import { useCallback, useContext, useEffect, useRef, useState } from 'react';
import { Client, type IMessage, type StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import SecurityContext from '@/context/security/security-context.ts';

const WEBSOCKET_URL = 'http://localhost:8080/ws';

export interface UseWebSocketClient {
  client: Client | null;
  isConnected: boolean;
  subscribe: (
    destination: string,
    handler: (msg: IMessage) => void
  ) => StompSubscription | null;
  publish: (destination: string, body: any) => void;
}

export function useWebSocketClient(): UseWebSocketClient {
  const { getAccessToken } = useContext(SecurityContext);
  const token = getAccessToken();

  const stompRef = useRef<Client | null>(null);
  const [isConnected, setIsConnected] = useState(false);

  const connect = useCallback(() => {
    if (!token) return;

    if (stompRef.current) {
      stompRef.current.deactivate();
    }

    const socket = new SockJS(WEBSOCKET_URL);

    const client = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      onConnect: () => {
        setIsConnected(true);
      },
      onDisconnect: () => {
        setIsConnected(false);
      },
      onStompError: () => {
        setIsConnected(false);
      },
    });

    stompRef.current = client;
    client.activate();
  }, [token]);

  useEffect(() => {
    if (token) connect();

    return () => {
      stompRef.current?.deactivate();
    };
  }, [connect]);

  const subscribe = (destination: string, handler: (msg: IMessage) => void) => {
    const client = stompRef.current;
    if (!client || !client.active) return null;
    return client.subscribe(destination, handler);
  };

  const publish = (destination: string, body: any) => {
    const client = stompRef.current;
    if (!client || !client.active) return;

    client.publish({
      destination,
      body: JSON.stringify(body),
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
    });
  };

  // eslint-disable-next-line react-hooks/refs
  return { client: stompRef.current, isConnected, subscribe, publish };
}
