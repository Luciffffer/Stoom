import {useQuery} from "@tanstack/react-query";
import {getMatchOfSession} from "../services/matchService.ts";


export function useMatchForSession(sessionId: string) {
    const {isLoading, isError, data: match, refetch} = useQuery({

        queryKey: ['match'],
        queryFn: () => getMatchOfSession(sessionId),
    })

    return {
        refetch,
        isLoading,
        isError,
        match,
    }
}