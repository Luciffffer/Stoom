import type {Board} from "../../model/board.ts";
import BoardCell from "./BoardCell.tsx";
import styles from './Board.module.scss'




interface BoardComponentProps{
    board: Board
}


export default function BoardComponent({ board }: BoardComponentProps) {
    return (
        <div className={styles.board}>
            {board.grid.map((row, rowIndex) =>
                row.map((cell, colIndex) => (
                    <BoardCell key={`${rowIndex}-${colIndex}`} cell={cell} />
                ))
            )}
        </div>
    );
}


