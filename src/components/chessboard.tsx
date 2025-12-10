import { Chess, type Color, type Square } from 'chess.js';
import { useState } from 'react';

interface ChessboardProps {
  playerColor: Color;
}

const getPieceImage = (piece: { color: string; type: string }) => {
  if (!piece) return null;
  const color = piece.color;
  const type = piece.type === 'n' ? 'n' : piece.type.toLowerCase();
  return `/play/blitz-chess/maestro/${color}${type}.svg`;
};

function Chessboard({ playerColor }: ChessboardProps) {
  const [game, setGame] = useState(new Chess());
  const [selectedSquare, setSelectedSquare] = useState<Square | null>(null);
  const [possibleMoves, setPossibleMoves] = useState<Square[]>([]);

  const makeMove = (move: { from: Square; to: Square; promotion?: string }) => {
    const newGame = new Chess(game.fen());

    try {
      const result = newGame.move(move);

      if (result) {
        setGame(newGame);
        setSelectedSquare(null);
        setPossibleMoves([]);
        return true;
      }
    } catch (e) {
      console.log(e);
      return false;
    }
    return false;
  };

  const onSquareClick = (square: Square) => {
    if (selectedSquare === square) {
      setSelectedSquare(null);
      setPossibleMoves([]);
      return;
    }

    if (selectedSquare) {
      const moveSuccess = makeMove({
        from: selectedSquare,
        to: square,
        promotion: 'q', // auto-promote to queen (Change later)
      });

      if (moveSuccess) return;
    }

    const piece = game.get(square);
    if (
      piece &&
      piece.color === game.turn() &&
      (playerColor ? piece.color === playerColor : true)
    ) {
      setSelectedSquare(square);

      // Calculate valid moves
      const moves = game.moves({ square, verbose: true });
      const destinations = moves.map(m => m.to);
      setPossibleMoves(destinations);
    } else {
      // Clicked empty square
      setSelectedSquare(null);
      setPossibleMoves([]);
    }
  };

  const board = game.board();

  const displayBoard = playerColor === 'w' ? board : [...board].reverse();

  return (
    <div>
      <div className="grid grid-cols-8 grid-rows-8 aspect-square">
        {displayBoard.map((row, rowIndex) =>
          row.map((piece, colIndex) => {
            // Calculate actual square notation
            const fileIndex = playerColor === 'w' ? colIndex : 7 - colIndex;
            const rankIndex = playerColor === 'w' ? 7 - rowIndex : rowIndex;

            const files = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'];
            const squareNotation = `${files[fileIndex]}${
              rankIndex + 1
            }` as Square;

            const isDark = (rowIndex + colIndex) % 2 === 1;
            const isSelected = selectedSquare === squareNotation;
            const isPossibleMove = possibleMoves.includes(squareNotation);

            return (
              <div
                key={squareNotation}
                className={`w-full h-full flex items-center justify-center aspect-square relative
                    text-gray-500 p-2
                  ${isDark ? 'bg-[#559A48]' : 'bg-[#DAEAD7]'}`}
                onClick={() => onSquareClick(squareNotation)}
              >
                {isSelected && (
                  <div
                    className="absolute top-0 left-0 w-full h-full bg-yellow-300/40 
                      pointer-events-none"
                  ></div>
                )}

                {isPossibleMove && (
                  <div
                    className="absolute top-0 left-0 w-full h-full 
                      flex items-center justify-center pointer-events-none"
                  >
                    <div className="w-1/4 h-1/4 rounded-full bg-black/20"></div>
                  </div>
                )}

                {piece && (
                  <img
                    src={getPieceImage(piece)!}
                    className="z-10 pointer-events-none"
                    alt={`${piece.color}${piece.type}`}
                  />
                )}

                {/* Coordinates */}
                {colIndex === 0 && (
                  <span
                    className="absolute top-1/2 h-fit -translate-y-1/2 -left-6 pointer-events-none
                      font-medium font-heading"
                  >
                    {rankIndex + 1}
                  </span>
                )}
                {rowIndex === 7 && (
                  <span
                    className="absolute left-1/2 h-fit -translate-x-1/2 -bottom-9 pointer-events-none
                      font-medium font-heading"
                  >
                    {files[fileIndex]}
                  </span>
                )}
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}

export default Chessboard;
