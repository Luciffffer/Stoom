import type {Board} from "../../model/board.ts";
import BoardCell from "./BoardCell.tsx";
import styles from './Board.module.scss'




interface BoardComponentProps {
    board: Board;
    disabled: boolean;
    onClickCell: (row: number, col: number) => void;
}



export default function BoardComponent({ board, disabled, onClickCell }: BoardComponentProps) {
    return (
        <div className={`${styles.board} ${disabled ? styles.disabled : ""}`}>
            {board.grid.map((row, rowIndex) =>
                row.map((cell, colIndex) => (
                    <BoardCell
                        key={`${rowIndex}-${colIndex}`}
                        cell={cell}
                        onClick={() => onClickCell(rowIndex, colIndex)
                    } />
                ))
            )}
        </div>
    );
}


