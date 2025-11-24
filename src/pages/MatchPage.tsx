import {useParams} from "react-router-dom";
import BoardComponent from "../components/board/BoardComponent.tsx";
import {useMatchForSession} from "../hooks/useMatch.tsx";
import LoadingMessage from "../components/common/loadingMessage/LoadingMessage.tsx";
import PlayerList from "../components/player/PlayerList.tsx";
import type {Player} from "../model/player.ts";
import {useSession} from "../hooks/useSession.tsx";
import TurnStatus from "../components/turnStatus/TurnStatus.tsx";


export function MatchPage(){
    const {sessionId} = useParams()

    const { match, isLoading, isError, refetch } = useMatchForSession(sessionId!);

    const {session, isLoading: isLoadingSession, isError: isErrorSession } = useSession(sessionId!);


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


    return (
       <>
           <PlayerList leftPlayer={loggedInPlayer} rightPlayer={opponentPlayer} />
           <TurnStatus
               myTurn={myTurn}
               turnEnd={match.turnEndsAt}
               onExpire={() => {
                   refetch();
               }}
           />

           <BoardComponent board={match.board} />
       </>

    )
}