import { useWebSocket } from '@/context/websockets';
import { useQueryClient } from '@tanstack/react-query';
import { useEffect, useRef } from 'react';
import type { Lobby } from '@/model/lobby.ts';
import { lobbyKeys } from '@/api/keys/lobby.ts';

interface UseLobbySocketProps {
  lobbyId?: string;
  gameId?: string;
}

export function useLobbySocket({ lobbyId, gameId }: UseLobbySocketProps) {
  const { subscribe, isConnected } = useWebSocket();
  const wasConnected = useRef(isConnected);
  const queryClient = useQueryClient();

  console.log('useLobbySocket hook mounted', { lobbyId, gameId, isConnected });

  // Reconnect effect
  useEffect(() => {
    if (!lobbyId || !gameId) {
      console.log('No lobbyId or gameId, skipping reconnect effect');
      return;
    }

    console.log('Connection changed', {
      isConnected,
      wasConnected: wasConnected.current,
    });

    // If we just reconnected, refetch the lobby
    if (isConnected && !wasConnected.current) {
      console.log('Invalidating lobby query for gameId:', gameId);
      queryClient.invalidateQueries({ queryKey: lobbyKeys.current(gameId) });
    }

    wasConnected.current = isConnected;
  }, [isConnected, lobbyId, gameId, queryClient]);

  // Subscription effect
  useEffect(() => {
    if (!isConnected || !lobbyId || !gameId) {
      console.log(
        'Not connected or no lobbyId/gameId, skipping subscription effect'
      );
      return;
    }

    console.log('Subscribing to lobby topic:', `/topic/lobby.${lobbyId}`);
    const sub = subscribe(`/topic/lobby.${lobbyId}`, payload => {
      console.log('Received lobby update via websocket:', payload);
      const updatedLobby: Lobby = JSON.parse(payload.body);

      console.log('Updating cached lobby for gameId:', updatedLobby.gameId);
      queryClient.setQueryData(
        lobbyKeys.current(updatedLobby.gameId),
        updatedLobby
      );
    });

    return () => {
      console.log('Unsubscribing from lobby topic:', `/topic/lobby.${lobbyId}`);
      sub?.unsubscribe();
    };
  }, [isConnected, lobbyId, gameId, queryClient, subscribe]);

  return { isConnected };
}
