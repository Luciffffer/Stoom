import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  addAiPlayer,
  addLobby,
  createInviteForFriend,
  joinLobby,
  leaveLobby,
  updatePlayerReadyStatus,
} from '@/services/lobby/lobbyService.ts';
import type { CreateLobbyPayload, Lobby } from '@/model/lobby.ts';
import type { AxiosError } from 'axios';
import { lobbyKeys } from '@/api/keys/lobby.ts';
import { lobbyQueries } from '@/api/queries/lobby.ts';
import { useContext, useEffect, useRef } from 'react';
import securityContext from '@/context/security/security-context.ts';

interface BackendError {
  message: string;
}

export function useLobby(gameId?: string, enabled: boolean = false) {
  const {
    isLoading,
    isError,
    data: lobby,
    error: lobbyError,
  } = useQuery({ ...lobbyQueries.current(gameId), enabled });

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
  } = useQuery(lobbyQueries.last(gameId));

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
    mutationFn: () => leaveLobby(gameId),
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

export function useAddAiPlayer(gameId: string) {
  const queryClient = useQueryClient();
  const {
    mutate: addAiPlayerMutation,
    isPending: isAddingAiPlayer,
    isError: isErrorAddingAiPlayer,
    error: addAiPlayerError,
  } = useMutation<Lobby, AxiosError<BackendError>, string>({
    mutationFn: (difficulty: string) => addAiPlayer(gameId, difficulty),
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
    mutationFn: (isReady: boolean) => updatePlayerReadyStatus(gameId, isReady),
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

export function useInviteFriend(gameId: string) {
  const {
    mutate: inviteFriendMutation,
    isPending: isInvitingFriend,
    isError: isErrorInvitingFriend,
    error: inviteFriendError,
  } = useMutation<void, AxiosError<BackendError>, string>({
    mutationFn: (friendId: string) => createInviteForFriend(gameId, friendId),
  });

  return {
    inviteFriendMutation,
    isInvitingFriend,
    isErrorInvitingFriend,
    inviteFriendError,
  };
}

export function useLobbyAutoJoin(gameId: string, lobbyCode: string | null) {
  const { isAuthenticated } = useContext(securityContext);
  const { lobby, isLoading: isLoadingLobby } = useLobby(gameId, true);
  const {
    joinLobbyMutation,
    isJoiningLobby,
    isErrorJoiningLobby,
    joinLobbyError,
  } = useJoinLobby(gameId);

  // Keep track of what code we've already tried to join to avoid infinite loops
  const attemptedCodeRef = useRef<string | null>(null);

  useEffect(() => {
    if (
      lobbyCode &&
      isAuthenticated() &&
      !isJoiningLobby &&
      !isErrorJoiningLobby &&
      !isLoadingLobby &&
      lobby?.inviteCode !== lobbyCode &&
      attemptedCodeRef.current !== lobbyCode
    ) {
      attemptedCodeRef.current = lobbyCode;
      joinLobbyMutation(lobbyCode);
    }
  }, [
    lobbyCode,
    isAuthenticated,
    joinLobbyMutation,
    isJoiningLobby,
    isErrorJoiningLobby,
    isLoadingLobby,
    lobby?.inviteCode,
  ]);

  return {
    joinLobbyMutation,
    isJoiningLobby,
    isErrorJoiningLobby,
    joinLobbyError,
  };
}
