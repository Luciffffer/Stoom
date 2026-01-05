import { Client } from "@stomp/stompjs";
import { useEffect, useRef, useState } from "react";
import SockJS from "sockjs-client";
import type { MatchState } from "../models/match-state";
import type { Move } from "../models/move";
import { toast } from "sonner";
import type { ErrorMessage } from "@/models/error-message";
import type { Color } from "@/models/color";

interface JoinResponse {
  matchState: MatchState;
  yourColor: 'WHITE' | 'BLACK';
}

interface UsePlayOptions {
  ticket: string;
}

export function usePlay({ ticket }: UsePlayOptions) {
  const [matchState, setMatchState] = useState<MatchState | null>(null);
  const [color, setColor] = useState<Color | null>(null);
  const clientRef = useRef<Client | null>(null);

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS("/api/play/blitz-chess/ws"),
      reconnectDelay: 1000,
      connectHeaders: {
        ticket
      },
      onConnect: () => {
        client.subscribe('/user/queue/match.join', (message) => {
          const joinResponse: JoinResponse = JSON.parse(message.body);
          setMatchState(joinResponse.matchState);
          setColor(joinResponse.yourColor);
        });

        client.publish({
          destination: '/app/match.join'
        });

        client.subscribe('/user/queue/errors', (message) => {
          const error: ErrorMessage = JSON.parse(message.body);
          console.error("Error message from server:", message.body);
          if (error.code === 'INVALID_MOVE') {
            toast.error(`Invalid move: ${error.message}`);
          } else {
            toast.error(`Error: ${error.message}`);
          }
        });
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame);
        toast.error(`Connection refused. Please check your ticket and try again.`);
      }
    });

    client.activate();
    clientRef.current = client;

    return () => {
      client.deactivate();
    };
  }, [ticket]);

  useEffect(() => {
    if (matchState?.matchId && clientRef.current?.connected) {
      const subscription = clientRef.current.subscribe(
        `/topic/match.${matchState.matchId}`,
        (message) => {
          const updatedState = JSON.parse(message.body);
          console.log("Received match state update:", updatedState);
          setMatchState(updatedState);
        }
      );

      return () => {
        subscription.unsubscribe();
      };
    }
  }, [matchState?.matchId]);

  const publishMove = (move: Move) => {
    if (matchState?.matchId && clientRef.current?.connected) {
      clientRef.current.publish({
        destination: `/app/match.${matchState.matchId}.move`,
        body: JSON.stringify(move)
      });
    } else {
      console.warn("Cannot publish move: client not connected or matchId not available");
    }
  };

  const publishResignation = () => {
    if (matchState?.matchId && clientRef.current?.connected) {
      clientRef.current.publish({
        destination: `/app/match.${matchState.matchId}.resign`
      });
    } else {
      console.warn("Cannot publish resignation: client not connected or matchId not available");
    }
  }

  return {
    matchState,
    color,
    publishMove,
    publishResignation
  };
}