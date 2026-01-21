import { MatchContext } from '../match/context';
import type { ReviewMatchContextValue } from './context';
import { useEffect, useMemo, useState } from 'react';
import type { MatchReviewResponse } from '@/models/match-review-response';
import type { MatchState } from '@/models/match-state';
import { toast } from 'sonner';

interface ReviewMatchProviderProps {
  ticket: string;
  children: React.ReactNode;
}

const initialFen = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';

export function ReviewMatchProvider({
  ticket,
  children,
}: ReviewMatchProviderProps) {
  const [matchReview, setMatchReview] = useState<MatchReviewResponse | null>(
    null
  );
  const [currentMoveIndex, setCurrentMoveIndex] = useState<number>(0);
  const [isLoading, setIsLoading] = useState<boolean>(false);

  // Fetch match history on mount
  useEffect(() => {
    fetch(`/api/play/blitz-chess/matches/review?ticket=${ticket}`)
      .then(response => response.json())
      .then((data: MatchReviewResponse) => {
        setMatchReview(data);
        setCurrentMoveIndex(data.moveHistory.length);
        setIsLoading(false);
      })
      .catch(error => {
        toast.error('Failed to load match review.');
        console.error('Error fetching match review:', error);
        setIsLoading(false);
      });
  }, [ticket]);

  const currentMatchState: MatchState | null = useMemo(() => {
    if (!matchReview) return null;

    const currentFen =
      matchReview.moveHistory.length === 0
        ? initialFen
        : matchReview.moveHistory[currentMoveIndex - 1]?.fenSnapshot ||
          initialFen;

    const isAtEnd = currentMoveIndex === matchReview.moveHistory.length;

    const lastMove = matchReview.moveHistory[currentMoveIndex - 1] || null;

    return {
      matchId: matchReview.matchId,
      fen: currentFen,
      status: isAtEnd ? 'FINISHED' : 'IN_PROGRESS',
      whitePlayer: {
        ...matchReview.whitePlayer,
        secondsLeft: 0,
      },
      blackPlayer: {
        ...matchReview.blackPlayer,
        secondsLeft: 0,
      },
      lastMove,
      deadlineForNextMove: null,
      moveNumber: matchReview.moveHistory[currentMoveIndex]?.moveNumber || 0,
      matchResult: matchReview.matchResult,
    };
  }, [matchReview, currentMoveIndex]);

  const goToNextMove = () => {
    if (matchReview && currentMoveIndex < matchReview.moveHistory.length) {
      setCurrentMoveIndex(currentMoveIndex + 1);
    }
  };

  const goToPreviousMove = () => {
    if (currentMoveIndex > 0) {
      setCurrentMoveIndex(currentMoveIndex - 1);
    }
  };

  const goToMove = (index: number) => {
    if (matchReview && index >= 0 && index <= matchReview.moveHistory.length) {
      setCurrentMoveIndex(index);
    }
  };

  const goToStart = () => {
    setCurrentMoveIndex(0);
  };

  const goToEnd = () => {
    if (matchReview) {
      setCurrentMoveIndex(matchReview.moveHistory.length);
    }
  };

  const reviewData: ReviewMatchContextValue = {
    matchState: currentMatchState,
    color: matchReview?.yourColor || null,
    isLoading,
    currentMoveIndex,
    totalMoves: matchReview?.moveHistory.length || 0,
    moveHistory: matchReview?.moveHistory || [],
    goToNextMove,
    goToPreviousMove,
    goToMove,
    goToStart,
    goToEnd,
    canGoNext: matchReview
      ? currentMoveIndex < matchReview.moveHistory.length
      : false,
    canGoPrevious: currentMoveIndex > 0,
    publishMove: () => {}, // no-op in review mode
    publishResignation: () => {}, // no-op in review mode
  };

  return (
    <MatchContext.Provider value={reviewData}>{children}</MatchContext.Provider>
  );
}
