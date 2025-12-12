import {
  DndContext,
  type DragEndEvent,
  type DragStartEvent,
  PointerSensor,
  TouchSensor,
  useSensor,
  useSensors,
  MeasuringStrategy,
} from '@dnd-kit/core';
import { type Color, type Piece, type Square } from 'chess.js';
import { useCallback, useMemo, useState } from 'react';
import type { Move } from '../models/move';
import type { MatchState } from '../models/match-state';
import { useBoardSize } from '../hooks/use-board-size';
import { useChessGame } from '../hooks/use-chess-game';
import {
  FILES,
  getDisplayPosition,
  getSquareNotation,
} from '../lib/chess-utils';
import DroppableSquare from './droppable-square';
import DraggablePiece from './draggable-piece';
import PieceDragOverlay from './piece-drag-overlay';

interface ChessboardProps {
  matchState: MatchState | null;
  color: 'WHITE' | 'BLACK' | null;
  onMove?: (move: Move) => void;
}

// Measuring config for better performance
const measuringConfig = {
  droppable: {
    strategy: MeasuringStrategy.Always,
  },
};

function Chessboard({ matchState, color, onMove }: ChessboardProps) {
  const { boardSize, containerRef } = useBoardSize();
  const {
    game,
    selectedSquare,
    possibleMoves,
    handleSquareClick,
    handleDragStart,
    handleDragEnd,
    canDrag,
  } = useChessGame({
    matchState,
    onMove,
  });

  const [activePiece, setActivePiece] = useState<Piece | null>(null);

  const playerColor: Color = color === 'BLACK' ? 'b' : 'w';
  const board = game.board();
  const squareSize = boardSize / 8;

  const sensors = useSensors(
    useSensor(PointerSensor, {
      activationConstraint: {
        distance: 1,
      },
    }),
    useSensor(TouchSensor, {
      activationConstraint: {
        delay: 150,
        tolerance: 8,
      },
    })
  );

  const onDragStart = useCallback(
    (event: DragStartEvent) => {
      const square = event.active.id as Square;
      const piece = event.active.data.current?.piece as Piece;
      setActivePiece(piece);
      handleDragStart(square);
    },
    [handleDragStart]
  );

  const onDragEnd = useCallback(
    (event: DragEndEvent) => {
      const from = event.active.id as Square;
      const to = event.over?.id as Square | null;
      handleDragEnd(from, to);
      setActivePiece(null);
    },
    [handleDragEnd]
  );

  // Memoize possible moves set for O(1) lookup
  const possibleMovesSet = useMemo(
    () => new Set(possibleMoves),
    [possibleMoves]
  );

  // Pre-calculate square data
  const squares = useMemo(() => {
    return board.flatMap((row, rowIndex) =>
      row.map((piece, colIndex) => {
        const squareNotation = getSquareNotation(rowIndex, colIndex);
        const { displayRow, displayCol } = getDisplayPosition(
          rowIndex,
          colIndex,
          playerColor === 'w'
        );

        return {
          squareNotation,
          piece,
          displayRow,
          displayCol,
          isDark: (rowIndex + colIndex) % 2 === 1,
          actualRank: 8 - rowIndex,
          actualFile: FILES[colIndex],
        };
      })
    );
  }, [board, playerColor]);

  return (
    <div
      className="flex-1 flex items-center justify-center w-full"
      ref={containerRef}
    >
      <DndContext
        sensors={sensors}
        onDragStart={onDragStart}
        onDragEnd={onDragEnd}
        measuring={measuringConfig}
      >
        <div
          className="grid grid-cols-8 grid-rows-8 shadow-lg rounded-sm overflow-hidden"
          style={{ width: boardSize, height: boardSize }}
        >
          {squares.map(
            ({
              squareNotation,
              piece,
              displayRow,
              displayCol,
              isDark,
              actualRank,
              actualFile,
            }) => {
              const isSelected = selectedSquare === squareNotation;
              const isPossibleMove = possibleMovesSet.has(squareNotation);
              const canDragPiece = piece
                ? canDrag(squareNotation, playerColor)
                : false;

              return (
                <DroppableSquare
                  key={squareNotation}
                  square={squareNotation}
                  isDark={isDark}
                  isSelected={isSelected}
                  isPossibleMove={isPossibleMove}
                  displayRow={displayRow}
                  displayCol={displayCol}
                  actualRank={actualRank}
                  actualFile={actualFile}
                  hasPiece={piece !== null}
                  onClick={() => handleSquareClick(squareNotation, playerColor)}
                >
                  {piece && (
                    <DraggablePiece
                      piece={piece}
                      square={squareNotation}
                      canDrag={canDragPiece}
                    />
                  )}
                </DroppableSquare>
              );
            }
          )}
        </div>

        <PieceDragOverlay piece={activePiece} squareSize={squareSize} />
      </DndContext>
    </div>
  );
}

export default Chessboard;
