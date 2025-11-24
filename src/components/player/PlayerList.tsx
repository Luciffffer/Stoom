import styles from './PlayerList.module.scss'
import PlayerCard from "./PlayerCard.tsx";
import type {Player} from "../../model/player.ts";


interface PlayerListProps {
    leftPlayer: Player;
    rightPlayer: Player;
}


export default function PlayerList({ leftPlayer, rightPlayer }: PlayerListProps) {
    return (
        <div className={styles.playerList}>
           <PlayerCard player={leftPlayer} />
            <PlayerCard player={rightPlayer}/>
        </div>
    );
}