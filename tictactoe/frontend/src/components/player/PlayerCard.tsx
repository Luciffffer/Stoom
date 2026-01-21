import styles from './PlayerCard.module.scss'
import CircleSvg from '../../assets/circle.svg';
import CrossSvg from '../../assets/cross.svg';
import type {Player} from "../../model/player.ts";

interface PlayerCardProps {
    player: Player;
    active: boolean;
}

export default function PlayerCard({ player, active }: PlayerCardProps) {

    if (!player) return (
        <div className={styles.card}>
            <h3>Something went wrong</h3>
        </div>
    );

    return (
        <div className={`${styles.card} ${active ? styles.active : ""}`}>
            {player.symbol === 'O' && <img src={CircleSvg} alt="O" className={styles.icon} />}
            {player.symbol === 'X' && <img src={CrossSvg} alt="X" className={styles.icon} />}
            <h3>{player.username}</h3>
        </div>
    );
}
