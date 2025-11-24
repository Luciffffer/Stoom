import {useMutation, useQueryClient} from "@tanstack/react-query";
import {placeMove} from "../services/matchService.ts";
import toast from "react-hot-toast";


export interface PlaceMovePayload {
    matchId: string;
    sessionId: string;
    row: number;
    col: number;
}


export function usePlaceMove() {
    const queryClient = useQueryClient();

    const {mutate: placeMoveMutation, isPending, isError, error
    } = useMutation({
        mutationFn: (payload: PlaceMovePayload) => placeMove(payload),
        onSuccess: async (_) => {
            await queryClient.invalidateQueries({
                queryKey: ["match"]
            });
        },
        onError: () => {
            toast.error("Failed to place move, try again");
        },
    });

    return { placeMoveMutation, isPending, isError, error };
}