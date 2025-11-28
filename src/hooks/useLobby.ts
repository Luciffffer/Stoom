import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {addLobby, getLobby} from "@/services/lobbyService.ts";
import type {CreateLobbyPayload} from "@/model/lobby.ts";

export function useLobby() {
    const queryClient = useQueryClient();
    const {isLoading, isError, data: lobby} =
        useQuery(
            {
                queryKey: ['lobby'],
                queryFn: () => getLobby()
            });
    const {
        mutate: createLobbyMutation,
        isPending: isAddingLobby,
        isError: isErrorAddingLobby,
    } = useMutation(
        {
            mutationFn: (lobby: CreateLobbyPayload) => addLobby(lobby.gameId, lobby.type),
            onSuccess: () => queryClient.invalidateQueries({queryKey: ["lobby"]}),

        });
    return {
        isLoading,
        isError,
        lobby,
        createLobbyMutation: createLobbyMutation,
        isAddingLobby: isAddingLobby,
        isErrorAddingLobby: isErrorAddingLobby
    }
}