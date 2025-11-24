import {useParams} from "react-router-dom";
import BoardComponent from "../components/board/BoardComponent.tsx";
import {useMatchForSession} from "../hooks/useMatch.tsx";
import LoadingMessage from "../components/common/loadingMessage/LoadingMessage.tsx";


export function MatchPage(){
    const {sessionId} = useParams()

    const {match, isLoading, isError } = useMatchForSession(sessionId!);

    if(isLoading) return(
       <LoadingMessage/>
    )

    if (!match || isError) return (
        <div>
            <p>Something went wrong</p>
        </div>
    )


  /*  const board: Board = {
        boardId: "test-board-1",
        grid: [
            ["X", "O", ""],
            ["", "X", ""],
            ["O", "", ""]
        ]
    };*/

    return <BoardComponent board={match.board} />;
}