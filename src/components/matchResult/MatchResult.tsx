import { useEffect } from "react";
import styles from './MatchResult.module.scss';
import type { Player } from "../../model/player.ts";
import MatchResultConfetti from "./MatchResultConfetti.tsx";
import winSfx from "../../assets/sfx/game_end_win_sfx.mp3";

interface MatchResultProps {
    winner?: Player;   // optional when draw
    isDraw: boolean;
    loggedInPlayer: Player;
}

export default function MatchResult({ winner, isDraw, loggedInPlayer}: MatchResultProps) {

    const shouldCelebrate =
        isDraw || (winner && winner.userId === loggedInPlayer.userId);

    useEffect(() => {
        if (!shouldCelebrate) return;

        const audio = new Audio(winSfx);
        audio.volume = 1.0; // optional
        audio.play().catch(() => {});

    }, [shouldCelebrate]);


    return (
        <div className={styles.matchResult}>
            {/* Render confetti only under conditions */}
            {shouldCelebrate && <MatchResultConfetti />}


            {isDraw ? (
                <h3>It's a draw!</h3>
            ) : (
                <h3>{winner?.username} won the game!</h3>
            )}

        </div>
    );
}