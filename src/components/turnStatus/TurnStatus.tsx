import styles from './TurnStatus.module.scss'
import { useEffect, useState } from "react";

interface TurnStatusProps {
    myTurn: boolean;
    turnEnd: string;
    onExpire?: () => void;
}

export default function TurnStatus({ myTurn, turnEnd, onExpire }: TurnStatusProps) {
    const [remaining, setRemaining] = useState<number>(0);

    useEffect(() => {
        const end = new Date(turnEnd).getTime();

        // Immediately calculate on mount
        const updateRemaining = () => {
            const now = Date.now();
            const diff = Math.max(0, Math.floor((end - now) / 1000));
            setRemaining(diff);
            return diff;
        };

        // Run once instantly
        let initialDiff = updateRemaining();

        // If already expired, call onExpire and skip interval
        if (initialDiff <= 0) {
            onExpire?.();
            return;
        }

        const interval = setInterval(() => {
            const diff = updateRemaining();
            if (diff <= 0) {
                clearInterval(interval);
                onExpire?.();
            }
        }, 1000);

        return () => clearInterval(interval);
    }, [turnEnd, onExpire]);

    return (
        <div className={styles.turnStatus}>
            <h3>{myTurn ? "Your turn" : "Opponent's turn"}</h3>
            <div className={styles.timer}>
                {remaining}s
            </div>
        </div>
    );
}
