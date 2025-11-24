import styles from './PlayerList.module.scss'
import PlayerCard from "./PlayerCard.tsx";
import type {Player} from "../../model/player.ts";

interface PlayerListProps {
    leftPlayer: Player;
    rightPlayer: Player;
    currentPlayer: string; // userId of active player
}

export default function PlayerList({ leftPlayer, rightPlayer, currentPlayer }: PlayerListProps) {

    return (
        <div className={styles.playerList}>
            <PlayerCard
                player={leftPlayer}
                active={leftPlayer.userId === currentPlayer}
            />

            <PlayerCard
                player={rightPlayer}
                active={rightPlayer.userId === currentPlayer}
            />
        </div>
    );
}
