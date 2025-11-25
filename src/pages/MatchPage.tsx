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
import MatchResult from "../components/matchResult/MatchResult.tsx";
import clickSfx from "../assets/sfx/place_move_sfx01.mp3";
import backgroundMusic from "../assets/sfx/background_music.mp3";
import {useEffect} from "react";
import {useSettingsStore} from "../stores/useSettingsStore.ts";



export function MatchPage(){
    const {sessionId} = useParams()

    const { match, isLoading, isError, refetch } = useMatchForSession(sessionId!);

    const {session, isLoading: isLoadingSession, isError: isErrorSession } = useSession(sessionId!);


    const { placeMoveMutation} = usePlaceMove();

    const soundEnabled = useSettingsStore((s) => s.soundEnabled);

    useEffect(() => {
        const bg = new Audio(backgroundMusic);
        bg.loop = true;
        bg.volume = 0.2;

        if (soundEnabled) {
            // try to play immediately
            bg.play().catch(() => {
                // fallback: allow user interaction to start audio
                const handler = () => {
                    bg.play().catch(() => {});
                    window.removeEventListener("click", handler);
                };
                window.addEventListener("click", handler);
            });
        }

        // cleanup
        return () => {
            bg.pause();
            bg.currentTime = 0;
        };
    }, [soundEnabled]);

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


    // TODO: remove after full backend implementation
    // Simulate ai player won
    // (match as any).isOver = true;
    // (match as any).winner = "";

    // Simulate loggedInPlayer win
    // (match as any).isOver = true;
    // (match as any).winner = session.userId;

    // Simulate draw
    // (match as any).isOver = true;
    // (match as any).isDraw = true;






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
        const clickSound = new Audio(clickSfx);
        clickSound.play().catch(() => {});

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
            <PlayerList
                leftPlayer={loggedInPlayer}
                rightPlayer={opponentPlayer}
                currentPlayer={match.currentPlayer}
            />

            {/* Shared UI position */}
            <div style={{ marginTop: "1rem" }}>
                {match.isOver ? (
                    <MatchResult
                        isDraw={match.isDraw}
                        loggedInPlayer={loggedInPlayer}
                        winner={
                            match.isDraw
                                ? undefined
                                : match.winner === loggedInPlayer.userId
                                    ? loggedInPlayer
                                    : match.matchType === "AI"
                                        ? { username: "AI bot", symbol: match.aiSymbol! }
                                        : opponentPlayer
                        }
                    />
                ) : (
                    <TurnStatus
                        myTurn={myTurn}
                        turnEnd={match.turnEndsAt}
                        onExpire={() => refetch()}
                    />
                )}
            </div>

            {/* Board always visible */}
            <BoardComponent
                board={match.board}
                disabled={match.isOver}
                onClickCell={handleClickCell}
            />
        </>
    );



}