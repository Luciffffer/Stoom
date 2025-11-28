import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {addLobby, getLobby} from "@/services/lobbyService.ts";
import type {CreateLobbyPayload} from "@/model/lobby.ts";
import type {AxiosError} from "axios";

interface BackendError {
    message: string;
}


export function useLobby() {
    const queryClient = useQueryClient();
    const {isLoading, isError, data: lobby, error: lobbyError} =
        useQuery(
            {
                queryKey: ['lobby'],
                queryFn: () => getLobby(),
                refetchInterval: 1000,
            });
    const {
        mutate: createLobbyMutation,
        isPending: isAddingLobby,
        isError: isErrorAddingLobby,
        error: createLobbyError
    } = useMutation<unknown, AxiosError<BackendError>, CreateLobbyPayload>(
        {
            mutationFn: (lobby: CreateLobbyPayload) => addLobby(lobby.gameId, lobby.type),
            onSuccess: () => queryClient.invalidateQueries({queryKey: ["lobby"]}),

        });
    return {
        isLoadingLobby: isLoading,
        hasLobbyError: isError,
        lobby,
        createLobbyMutation: createLobbyMutation,
        isAddingLobby: isAddingLobby,
        isErrorAddingLobby,
        lobbyError,
        createLobbyError
    }
}