export type Cell = "X" | "O" | "";

export interface Board {
    id: string;
    grid: Cell[][];

}
