import {useQuery} from "@tanstack/react-query";
import {getMatchOfSession} from "../services/matchService.ts";


export function useMatchForSession(sessionId: string) {
    const {isLoading, isError, data: match, refetch} = useQuery({
        queryKey: ['match'],
        queryFn: () => getMatchOfSession(sessionId),
        refetchInterval: 1000,       // Poll every second
        refetchIntervalInBackground: true, // Keep polling even if tab is not focused
    })

    return {
        refetch,
        isLoading,
        isError,
        match,
    }
}