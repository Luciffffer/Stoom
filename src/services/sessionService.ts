import axios from "axios";
import type {Session} from "../model/session.ts";

export async function getSession(sessionId: string) {
    const { data } = await axios.get<Session>(`/sessions/${sessionId}`, {
        params: { sessionId }
    });

    return data;
}