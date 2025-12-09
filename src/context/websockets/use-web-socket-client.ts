import { useCallback, useContext, useEffect, useRef, useState } from 'react';
import { Client, type IMessage, type StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import SecurityContext from '@/context/security/security-context.ts';

const WEBSOCKET_URL = '/api/ws'; // using proxy

export interface UseWebSocketClient {
  isConnected: boolean;
  subscribe: (
    destination: string,
    handler: (msg: IMessage) => void
  ) => StompSubscription | null;
  publish: <T>(destination: string, body: T) => void;
  disconnect: () => void;
}

export function useWebSocketClient(logging = false): UseWebSocketClient {
  const { getAccessToken } = useContext(SecurityContext);
  const token = getAccessToken();

  const stompRef = useRef<Client | null>(null);
  const [isConnected, setIsConnected] = useState(false);

  const log = (...args: unknown[]) => {
    if (!logging) return;
    console.group('[WS]');
    console.log(...args);
    console.groupEnd();
  };

  const error = (...args: Array<unknown>) => {
    if (logging) console.error('[WS]', ...args);
  };

  const connect = useCallback(async () => {
    if (!token) return;

    if (stompRef.current) {
      await stompRef.current.deactivate();
    }

    const client = new Client({
      webSocketFactory: () => new SockJS(WEBSOCKET_URL), //  returns a *new* SockJS instance on every connection attempt
      reconnectDelay: 5000,
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      beforeConnect: async () => {
        log('Attempting to connect');
      },
      onConnect: () => {
        log('Connected');
        setIsConnected(true);
      },
      onDisconnect: () => {
        log('Disconnected');
        setIsConnected(false);
      },
      onWebSocketClose: (evt: Event) => {
        log('WebSocket closed, will attempt reconnect in 5s', evt);
        setIsConnected(false);
      },
      onStompError: frame => {
        error('STOMP Error:', frame.body);
        setIsConnected(false);
      },
    });

    stompRef.current = client;
    client.activate();
  }, [token]);

  // Reconnect when token changes
  useEffect(() => {
    if (token) connect();
    // Cleanup on unmount
    return () => {
      stompRef.current?.deactivate();
    };
  }, [token, connect]);

  const subscribe = (destination: string, handler: (msg: IMessage) => void) => {
    const client = stompRef.current;
    if (!client || !client.active) return null;
    log('Subscribing to', destination);
    return client.subscribe(destination, handler);
  };

  const publish = <T>(destination: string, body: T) => {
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
    log('Published to', destination, 'body:', body);
  };

  const disconnect = () => {
    stompRef.current?.deactivate();
    log('Disconnected called manually');
  };

  return {
    isConnected,
    subscribe,
    publish,
    disconnect,
  };
}
