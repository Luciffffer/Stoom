import axios from "axios";
import type {LobbyType} from "@/model/lobby.ts";

export const addLobby = (gameId: string, lobbyType: LobbyType) => {
    return axios.post('/api/lobbies', {
        gameId,
        type: lobbyType
    });
};