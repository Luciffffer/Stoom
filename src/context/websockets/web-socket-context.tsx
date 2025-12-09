import { createContext } from 'react';
import { type IMessage, type StompSubscription } from '@stomp/stompjs';

export interface WebSocketContextType {
  isConnected: boolean;

  // Method to subscribe to a destination
  subscribe: (
    destination: string,
    handler: (msg: IMessage) => void
  ) => StompSubscription | null;

  // Method to publish a message
  publish: <T>(destination: string, body: T) => void;

  // Method to manually disconnect
  disconnect: () => void;
}

// Create the WebSocketContext with a default/dummy value
export const WebSocketContext = createContext<WebSocketContextType>({
  isConnected: false,
  subscribe: () => null,
  publish: () => {},
  disconnect: () => {},
});
