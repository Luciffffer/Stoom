import { useContext } from 'react';
import { ChessboardContext } from './context';

export function useChessboard() {
  const context = useContext(ChessboardContext);
  if (!context) {
    throw new Error('useChessboard must be used within ChessboardProvider');
  }
  return context;
}