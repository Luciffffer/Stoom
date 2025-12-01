import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  addAiPlayer,
  addLobby,
  getLobby,
  leaveLobby,
  startGame,
} from '@/services/lobbyService.ts';
import type { CreateLobbyPayload, Lobby } from '@/model/lobby.ts';
import type { AxiosError } from 'axios';

interface BackendError {
  message: string;
}

export function useLobby(enabled = false) {
  const queryClient = useQueryClient();

  const {
    isLoading,
    isError,
    data: lobby,
    error: lobbyError,
  } = useQuery({
    queryKey: ['lobby'],
    queryFn: () => getLobby(),
    refetchInterval: 1000,
    enabled,
  });

  const {
    mutate: createLobbyMutation,
    isPending: isAddingLobby,
    isError: isErrorAddingLobby,
    error: createLobbyError,
  } = useMutation<unknown, AxiosError<BackendError>, CreateLobbyPayload>({
    mutationFn: (lobby: CreateLobbyPayload) =>
      addLobby(lobby.gameId, lobby.type),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['lobby'] }),
  });
  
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
      await queryClient.cancelQueries({ queryKey: ['lobby'] });
      queryClient.setQueryData<Lobby | null>(['lobby'], null);
    },
    onSuccess: () => {
      // Ensure cache stays null after successful leave
      queryClient.setQueryData<Lobby | null>(['lobby'], null);
    },
  });

  const {
    mutate: startGameMutation,
    isPending: isStartingGame,
    isError: isErrorStartingGame,
    error: startGameError,
  } = useMutation<Lobby, AxiosError<BackendError>>({
    mutationFn: () => startGame(),
    onSuccess: updatedLobby => {
      // update the lobby in cache
      queryClient.setQueryData<Lobby>(['lobby'], updatedLobby);
    },
  });

  const {
    mutate: addAiPlayerMutation,
    isPending: isAddingAiPlayer,
    isError: isErrorAddingAiPlayer,
    error: addAiPlayerError,
  } = useMutation<Lobby, AxiosError<BackendError>>({
    mutationFn: () => addAiPlayer(),
    onSuccess: updatedLobby => {
      queryClient.setQueryData<Lobby>(['lobby'], updatedLobby);
    },
  });

  return {
    isLoading,
    isError,
    lobby,
    createLobbyMutation,
    isAddingLobby,
    isErrorAddingLobby,
    lobbyError,
    createLobbyError,
    leaveLobbyMutation,
    isLeavingLobby,
    isErrorLeavingLobby,
    leaveLobbyError,
    startGameMutation,
    isStartingGame,
    isErrorStartingGame,
    startGameError,
    addAiPlayerMutation,
    isAddingAiPlayer,
    isErrorAddingAiPlayer,
    addAiPlayerError,
  };
}
