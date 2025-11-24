import {useParams} from "react-router-dom";
import BoardComponent from "../components/board/BoardComponent.tsx";
import {useMatchForSession} from "../hooks/useMatch.tsx";
import LoadingMessage from "../components/common/loadingMessage/LoadingMessage.tsx";
import PlayerList from "../components/player/PlayerList.tsx";
import type {Player} from "../model/player.ts";
import {useSession} from "../hooks/useSession.tsx";
import TurnStatus from "../components/turnStatus/TurnStatus.tsx";
import {usePlaceMove} from "../hooks/usePlaceMove.tsx";
import toast from "react-hot-toast";


export function MatchPage(){
    const {sessionId} = useParams()

    const { match, isLoading, isError, refetch } = useMatchForSession(sessionId!);

    const {session, isLoading: isLoadingSession, isError: isErrorSession } = useSession(sessionId!);


    const { placeMoveMutation} = usePlaceMove();




    if(isLoading || isLoadingSession) return(
       <LoadingMessage/>
    )

    if (!match || isError || !sessionId || !session || isErrorSession) return (
        <div>
            <p>Something went wrong</p>
        </div>
    )

    const loggedInPlayer: Player = { ...session };


    console.log(loggedInPlayer);

    const opponentPlayer: Player =
        match.matchType === "AI"
            ? {
                username: "AI bot",
                symbol: match.aiSymbol!,
            }
            : {
                userId: match.opponentUserId,
                username: match.opponentUsername,
                symbol: match.opponentSymbol,
            };

    const myTurn = match.currentPlayer === session.userId;


    function handleClickCell(row: number, col: number) {

        if (!myTurn) {
            toast.error("Not your turn!");
            return;
        }

        console.log("Clicked Cell ["+row+", "+col+"]");
        placeMoveMutation({
            matchId: match!.id,
            sessionId: sessionId!,
            row,
            col,
        });
    }


    return (
       <>
           <PlayerList leftPlayer={loggedInPlayer} rightPlayer={opponentPlayer} currentPlayer={match.currentPlayer} />
           <TurnStatus
               myTurn={myTurn}
               turnEnd={match.turnEndsAt}
               onExpire={() => {
                   refetch();
               }}
           />


           <BoardComponent
               board={match.board}
               onClickCell={handleClickCell}
           />
       </>

    )
}