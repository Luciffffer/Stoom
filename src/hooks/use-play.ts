import { Client, type StompSubscription } from "@stomp/stompjs";
import { useEffect, useRef, useState } from "react";
import SockJS from "sockjs-client";
import type { MatchState } from "../models/match-state";
import type { Move } from "../models/move";
import { toast } from "sonner";
import type { ErrorMessage } from "@/models/error-message";
import type { Color } from "@/models/color";

interface JoinResponse {
  matchState: MatchState;
  yourColor: Color;
}

interface UsePlayOptions {
  ticket: string;
}

export function usePlay({ ticket }: UsePlayOptions) {
  const [matchState, setMatchState] = useState<MatchState | null>(null);
  const [color, setColor] = useState<Color | null>(null);
  const [isConnected, setIsConnected] = useState(false);
  const clientRef = useRef<Client | null>(null);

  // --- Establish WebSocket connection and handle subscriptions ---

  useEffect(() => {
    const subscriptions: StompSubscription[] = [];

    const client = new Client({
      webSocketFactory: () => new SockJS("/api/play/blitz-chess/ws"),
      reconnectDelay: 1000,
      connectHeaders: {
        ticket
      },
      onConnect: () => {
        setIsConnected(true);

        // Listen for error messages
        const errorSub = client.subscribe('/user/queue/errors', (message) => {
          const error: ErrorMessage = JSON.parse(message.body);
          console.error("Error message from server:", message.body);
          if (error.code === 'INVALID_MOVE') {
            toast.error(`Invalid move: ${error.message}`);
          } else {
            toast.error(`Error: ${error.message}`);
          }
        });
        subscriptions.push(errorSub);

        // Start listening to join response
        const joinSub = client.subscribe('/user/queue/match.join', (message) => {
          const joinResponse: JoinResponse = JSON.parse(message.body);
          setMatchState(joinResponse.matchState);
          setColor(joinResponse.yourColor);
        });
        subscriptions.push(joinSub);

        // Send join request
        client.publish({
          destination: '/app/match.join'
        });
      },
      onDisconnect: () => {
        setIsConnected(false);
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame);
        const errorMessage = frame.headers?.message || 'Connection error occurred';
        toast.error(errorMessage);
      }
    });

    client.activate();
    clientRef.current = client;

    return () => {
      subscriptions.forEach(sub => sub.unsubscribe());
      client.deactivate();
    };
  }, [ticket]);

  useEffect(() => {
    if (matchState?.matchId && clientRef.current?.connected) {

      // Once joined and join response received, subscribe to match updates
      const subscription = clientRef.current.subscribe(
        `/topic/match.${matchState.matchId}`,
        (message) => {
          const updatedState: MatchState = JSON.parse(message.body);
          console.log("Received match state update:", updatedState);
          setMatchState(updatedState);
        }
      );

      return () => {
        subscription.unsubscribe();
      };
    }
  }, [matchState?.matchId]);

  // --- Functions to publish moves and resignations ---

  const publishMove = (move: Move) => {
    if (!clientRef.current?.connected) {
      console.warn("Cannot publish move: client not connected");
      toast.error("Not connected to server");
      throw new Error("Client not connected");
    }

    if (!matchState?.matchId) {
      console.warn("Cannot publish move: matchId not available");
      throw new Error("Match ID not available");
    }

    clientRef.current.publish({
      destination: `/app/match.${matchState.matchId}.move`,
      body: JSON.stringify(move)
    });
  };

  const publishResignation = () => {
    if (!clientRef.current?.connected) {
      console.warn("Cannot publish resignation: client not connected");
      toast.error("Not connected to server");
      throw new Error("Client not connected");
    }
    
    if (!matchState?.matchId) {
      console.warn("Cannot publish resignation: matchId not available");
      throw new Error("Match ID not available");
    }

    clientRef.current.publish({
      destination: `/app/match.${matchState.matchId}.resign`
    });
  }

  return {
    matchState,
    color,
    isConnected,
    publishMove,
    publishResignation
  };
}