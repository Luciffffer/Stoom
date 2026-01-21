import type { Cell } from "../../model/board";
import styles from './BoardCell.module.scss'
import CircleSvg from '../../assets/circle.svg';
import CrossSvg from '../../assets/cross.svg';


interface BoardCellProps {
    cell: Cell;
    onClick?: () => void;
}


export default function BoardCell({ cell, onClick }: BoardCellProps) {
    const cellClassName = `${styles.boardCell} ${cell ? styles.disabled : ''}`;

    return (
        <div className={cellClassName} onClick={onClick}>
            {cell === 'O' && <img src={CircleSvg} alt="O" className={styles.icon} />}
            {cell === 'X' && <img src={CrossSvg} alt="X" className={styles.icon} />}
        </div>
    );
}