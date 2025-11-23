import type {Match} from "../model/match.ts";
import axios from "axios";

export async function getMatchOfSession(sessionId: string) {
    const { data } = await axios.get<Match>(`/matches`, {
        params: { sessionId }
    });

    return data;
}