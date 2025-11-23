import {useParams} from "react-router-dom";
import BoardComponent from "../components/board/BoardComponent.tsx";
import type {Board} from "../model/board.ts";


export function MatchPage(){
    const {sessionId} = useParams()

    // const {match, isLoading, isError } = useMatch(roomId!);

    const board: Board = {
        boardId: "test-board-1",
        grid: [
            ["X", "O", ""],
            ["", "X", ""],
            ["O", "", ""]
        ]
    };

    return <BoardComponent board={board} />;

}