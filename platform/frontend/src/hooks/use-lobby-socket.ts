import { useWebSocket } from '@/context/websockets';
import { useQueryClient } from '@tanstack/react-query';
import { useEffect, useRef } from 'react';
import type { Lobby } from '@/model/lobby.ts';
import { lobbyKeys } from '@/api/keys/lobby.ts';

interface UseLobbySocketProps {
  lobbyId?: string;
  gameId?: string;
  queryType: 'current' | 'last';
}

export function useLobbySocket({
  lobbyId,
  gameId,
  queryType,
}: UseLobbySocketProps) {
  const { subscribe, isConnected } = useWebSocket();
  const wasConnected = useRef(isConnected);
  const queryClient = useQueryClient();

  // Reconnect effect
  useEffect(() => {
    if (!lobbyId || !gameId) {
      return;
    }

    // If we just reconnected, refetch the lobby
    if (isConnected && !wasConnected.current) {
      queryClient.invalidateQueries({
        queryKey: lobbyKeys[queryType](gameId),
      });
    }

    wasConnected.current = isConnected;
  }, [isConnected, lobbyId, gameId, queryClient, queryType]);

  // Subscription effect
  useEffect(() => {
    if (!isConnected || !lobbyId || !gameId) {
      return;
    }

    const sub = subscribe(`/topic/lobby.${lobbyId}`, payload => {
      const updatedLobby: Lobby = JSON.parse(payload.body);

      queryClient.setQueryData(
        lobbyKeys[queryType](updatedLobby.gameId),
        updatedLobby
      );
    });

    return () => {
      sub?.unsubscribe();
    };
  }, [isConnected, lobbyId, gameId, queryClient, subscribe, queryType]);

  return { isConnected };
}
