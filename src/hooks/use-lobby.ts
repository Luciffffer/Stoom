import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  addAiPlayer,
  addLobby,
  joinLobby,
  leaveLobby,
  startGame,
  updatePlayerReadyStatus,
} from '@/services/lobby/lobbyService.ts';
import type { CreateLobbyPayload, Lobby } from '@/model/lobby.ts';
import type { AxiosError } from 'axios';
import { lobbyKeys } from '@/api/keys/lobby.ts';
import { lobbyQueries } from '@/api/queries/lobby.ts';

interface BackendError {
  message: string;
}

export function useLobby(gameId?: string, enabled = false) {
  const {
    isLoading,
    isError,
    data: lobby,
    error: lobbyError,
  } = useQuery({
    ...lobbyQueries.current(gameId),
    refetchInterval: 1000,
    enabled,
    gcTime: 0,
    staleTime: 0,
  });

  return {
    isLoading,
    isError,
    lobby,
    lobbyError,
  };
}

export function useLastLobby(gameId?: string) {
  const {
    data: lastLobby,
    isLoading,
    isError,
    error: lastLobbyError,
  } = useQuery({
    ...lobbyQueries.last(gameId),
    refetchInterval: 1000,
  });

  return {
    lastLobby,
    isLoading,
    isError,
    lastLobbyError,
  };
}

export function useCreateLobby(gameId: string) {
  const queryClient = useQueryClient();
  const {
    mutate: createLobbyMutation,
    isPending: isAddingLobby,
    isError: isErrorAddingLobby,
    error: createLobbyError,
  } = useMutation<unknown, AxiosError<BackendError>, CreateLobbyPayload>({
    mutationFn: (lobby: CreateLobbyPayload) =>
      addLobby(lobby.gameId, lobby.type),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: lobbyKeys.current(gameId) }),
  });

  return {
    createLobbyMutation,
    isAddingLobby,
    isErrorAddingLobby,
    createLobbyError,
  };
}

export function useLeaveLobby(gameId: string) {
  const queryClient = useQueryClient();
  const {
    mutate: leaveLobbyMutation,
    isPending: isLeavingLobby,
    isError: isErrorLeavingLobby,
    error: leaveLobbyError,
  } = useMutation({
    mutationFn: () => leaveLobby(),
    onMutate: async () => {
      await queryClient.cancelQueries({ queryKey: lobbyKeys.current(gameId) });
    },
    onSuccess: () => {
      queryClient.setQueryData<Lobby | null>(lobbyKeys.current(gameId), null);
    },
  });

  return {
    leaveLobbyMutation,
    isLeavingLobby,
    isErrorLeavingLobby,
    leaveLobbyError,
  };
}

export function useStartGame(gameId: string) {
  const queryClient = useQueryClient();
  const {
    mutate: startGameMutation,
    isPending: isStartingGame,
    isError: isErrorStartingGame,
    error: startGameError,
  } = useMutation<Lobby, AxiosError<BackendError>>({
    mutationFn: () => startGame(),
    onSuccess: updatedLobby => {
      // update the lobby in cache
      queryClient.setQueryData<Lobby>(lobbyKeys.current(gameId), updatedLobby);
    },
  });

  return {
    startGameMutation,
    isStartingGame,
    isErrorStartingGame,
    startGameError,
  };
}

export function useAddAiPlayer(gameId: string) {
  const queryClient = useQueryClient();
  const {
    mutate: addAiPlayerMutation,
    isPending: isAddingAiPlayer,
    isError: isErrorAddingAiPlayer,
    error: addAiPlayerError,
  } = useMutation<Lobby, AxiosError<BackendError>, string>({
    mutationFn: (difficulty: string) => addAiPlayer(difficulty),
    onSuccess: updatedLobby => {
      queryClient.setQueryData<Lobby>(lobbyKeys.current(gameId), updatedLobby);
    },
  });

  return {
    addAiPlayerMutation,
    isAddingAiPlayer,
    isErrorAddingAiPlayer,
    addAiPlayerError,
  };
}

export function useJoinLobby(gameId: string) {
  const queryClient = useQueryClient();
  const {
    mutate: joinLobbyMutation,
    isPending: isJoiningLobby,
    isError: isErrorJoiningLobby,
    error: joinLobbyError,
  } = useMutation<Lobby, AxiosError<BackendError>, string>({
    mutationFn: (inviteCode: string) => joinLobby(inviteCode),
    onSuccess: updatedLobby => {
      // Update the cache with the new lobby
      queryClient.setQueryData<Lobby>(lobbyKeys.current(gameId), updatedLobby);
    },
  });

  return {
    joinLobbyMutation,
    isJoiningLobby,
    isErrorJoiningLobby,
    joinLobbyError,
  };
}

export function useUpdatePlayerReadyStatus(gameId: string) {
  const queryClient = useQueryClient();

  const {
    mutate: updateReadyStatusMutation,
    isPending,
    isError,
    error,
  } = useMutation<Lobby, AxiosError<BackendError>, boolean>({
    mutationFn: (isReady: boolean) => updatePlayerReadyStatus(isReady),
    onSuccess: updatedLobby => {
      queryClient.setQueryData<Lobby>(lobbyKeys.current(gameId), updatedLobby);
    },
  });

  return {
    updateReadyStatusMutation,
    isPending,
    isError,
    error,
  };
}
