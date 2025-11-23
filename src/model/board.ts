export type Cell = "X" | "O" | "";

export interface Board {
    boardId: string;
    grid: Cell[][];
}
