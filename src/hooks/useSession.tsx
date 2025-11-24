import {useQuery} from "@tanstack/react-query";
import {getSession} from "../services/sessionService.ts";


export function useSession(sessionId: string) {
    const {isLoading, isError, data: session} = useQuery({

        queryKey: ['session'],
        queryFn: () => getSession(sessionId),
    })

    return {
        isLoading,
        isError,
        session,
    }
}