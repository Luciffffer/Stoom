import type {Match} from "../model/match.ts";
import axios from "axios";
import type {PlaceMovePayload} from "../hooks/usePlaceMove.tsx";

export async function getMatchOfSession(sessionId: string) {
    const { data } = await axios.get<Match>(`/matches`, {
        params: { sessionId }
    });

    return data;
}

export async function placeMove(payload: PlaceMovePayload) {
    const { matchId, sessionId, row, col } = payload;
    const { data } = await axios.post(`/api/match/${matchId}/move`, { sessionId, row, col });
    return data;
}