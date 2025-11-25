import { useEffect, useState } from "react";
import styles from './MatchResult.module.scss';
import type { Player } from "../../model/player.ts";
import { useNavigate } from "react-router-dom";
import MatchResultConfetti from "./MatchResultConfetti.tsx";
import winSfx from "../../assets/sfx/game_end_win_sfx.mp3";

interface MatchResultProps {
    winner?: Player;   // optional when draw
    isDraw: boolean;
    loggedInPlayer: Player;
}

export default function MatchResult({ winner, isDraw, loggedInPlayer}: MatchResultProps) {
    const [seconds, setSeconds] = useState(15);
    const navigate = useNavigate();


    useEffect(() => {
        const interval = setInterval(() => {
            setSeconds((prev) => prev - 1);
        }, 1000);

        return () => clearInterval(interval);
    }, []);

    useEffect(() => {
        if (seconds <= 0) {
            navigate("/platform");
        }
    }, [seconds, navigate]);




    function handleManualRedirect() {
        navigate("/platform");
    }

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

            <div className={styles.redirect}>
                <p>
                    You will be redirected back to the platform in {seconds} seconds…
                </p>
                <button className={styles.linkBtn} onClick={handleManualRedirect}>
                    Or click here
                </button>
            </div>
        </div>
    );
}
