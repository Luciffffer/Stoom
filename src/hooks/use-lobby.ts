import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  addAiPlayer,
  addLobby,
  joinLobby,
  leaveLobby,
  startGame,
} from '@/services/lobbyService.ts';
import type { CreateLobbyPayload, Lobby } from '@/model/lobby.ts';
import type { AxiosError } from 'axios';
import { lobbyKeys } from '@/api/keys/lobby.ts';
import { lobbyQueries } from '@/api/queries/lobby.ts';

interface BackendError {
  message: string;
}

export function useLobby(enabled = false) {
  const {
    isLoading,
    isError,
    data: lobby,
    error: lobbyError,
  } = useQuery({
    ...lobbyQueries.current(),
    refetchInterval: 1000,
    enabled,
  });

  return {
    isLoading,
    isError,
    lobby,
    lobbyError,
  };
}

export function useCreateLobby() {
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
      queryClient.invalidateQueries({ queryKey: lobbyKeys.current() }),
  });

  return {
    createLobbyMutation,
    isAddingLobby,
    isErrorAddingLobby,
    createLobbyError,
  };
}

export function useLeaveLobby() {
  const queryClient = useQueryClient();
  const {
    mutate: leaveLobbyMutation,
    isPending: isLeavingLobby,
    isError: isErrorLeavingLobby,
    error: leaveLobbyError,
  } = useMutation({
    mutationFn: () => leaveLobby(),
    onMutate: async () => {
      // Optimistically set lobby to null
      // We do this because after the mutation succeeds, the lobby will be gone
      // and the backend will return a 404 if we try to refetch it
      // meaning the cache would be stuck with the old lobby data
      await queryClient.cancelQueries({ queryKey: lobbyKeys.current() });
      queryClient.setQueryData<Lobby | null>(lobbyKeys.current(), null);
    },
    onSuccess: () => {
      // Ensure cache stays null after successful leave
      queryClient.setQueryData<Lobby | null>(lobbyKeys.current(), null);
    },
  });

  return {
    leaveLobbyMutation,
    isLeavingLobby,
    isErrorLeavingLobby,
    leaveLobbyError,
  };
}

export function useStartGame() {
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
      queryClient.setQueryData<Lobby>(lobbyKeys.current(), updatedLobby);
    },
  });

  return {
    startGameMutation,
    isStartingGame,
    isErrorStartingGame,
    startGameError
  };
}

export function useAddAiPlayer() {
  const queryClient = useQueryClient();
  const {
    mutate: addAiPlayerMutation,
    isPending: isAddingAiPlayer,
    isError: isErrorAddingAiPlayer,
    error: addAiPlayerError,
  } = useMutation<Lobby, AxiosError<BackendError>>({
    mutationFn: () => addAiPlayer(),
    onSuccess: updatedLobby => {
      queryClient.setQueryData<Lobby>(lobbyKeys.current(), updatedLobby);
    },
  });

  return {
    addAiPlayerMutation,
    isAddingAiPlayer,
    isErrorAddingAiPlayer,
    addAiPlayerError,
  };
}

export function useJoinLobby() {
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
      queryClient.setQueryData<Lobby>(lobbyKeys.current(), updatedLobby);
    },
  });

  return {
    joinLobbyMutation,
    isJoiningLobby,
    isErrorJoiningLobby,
    joinLobbyError,
  };
}
