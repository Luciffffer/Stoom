import type { Chess } from "chess.js";
import { useEffect, useRef } from "react";
import { basename } from "@/App";
import type { MatchState } from "@/models/match-state";
import type { MoveRecord } from "@/models/move-record";

interface UseChessSoundsOptions {
  game: Chess;
  matchState: MatchState | null;
  enabled?: boolean;
}

export function useChessSounds({ game, matchState, enabled = true }: UseChessSoundsOptions) {
  const moveAudioRef = useRef<HTMLAudioElement | null>(null);
  const checkAudioRef = useRef<HTMLAudioElement | null>(null);
  const captureAudioRef = useRef<HTMLAudioElement | null>(null);
  const castleAudioRef = useRef<HTMLAudioElement | null>(null);
  const gameoverAudioRef = useRef<HTMLAudioElement | null>(null);
  const prevMoveRef = useRef<MoveRecord | null>(null);
  const hasUserInteractedRef = useRef(false);
  const isInitialLoadRef = useRef(true);

  // Initialize audio elements
  useEffect(() => {
    if (!enabled) return;

    moveAudioRef.current = new Audio(`${basename}/audio/move.mp3`);
    checkAudioRef.current = new Audio(`${basename}/audio/check.mp3`);
    captureAudioRef.current = new Audio(`${basename}/audio/capture.mp3`);
    castleAudioRef.current = new Audio(`${basename}/audio/castling.mp3`);
    gameoverAudioRef.current = new Audio(`${basename}/audio/gameover.mp3`);

    moveAudioRef.current.load();
    checkAudioRef.current.load();
    captureAudioRef.current.load();
    castleAudioRef.current.load();
    gameoverAudioRef.current.load();

    const enableAudio = () => {
      hasUserInteractedRef.current = true;
    }

    window.addEventListener('mousedown', enableAudio, { once: true });
    window.addEventListener('keydown', enableAudio, { once: true });

    return () => {
      moveAudioRef.current = null;
      checkAudioRef.current = null;
      captureAudioRef.current = null;
      castleAudioRef.current = null;
      gameoverAudioRef.current = null;
      window.removeEventListener('mousedown', enableAudio);
      window.removeEventListener('keydown', enableAudio);
    };
  }, [enabled]);

  // Play sounds on move
  useEffect(() => {
    if (!enabled || !matchState?.lastMove) return;

    if (isInitialLoadRef.current) {
      // Skip sound on initial load
      isInitialLoadRef.current = false;
      prevMoveRef.current = matchState.lastMove;
      return;
    }

    if (
      prevMoveRef.current &&
      prevMoveRef.current.from === matchState.lastMove.from &&
      prevMoveRef.current.to === matchState.lastMove.to
    ) {
      // Same move as before, do nothing
      return;
    }

    prevMoveRef.current = matchState.lastMove;

    if (!hasUserInteractedRef.current) {
      // User has not interacted yet, do not play sound
      return;
    }

    const isGameOver = matchState.status !== 'IN_PROGRESS';
    const isCheck = matchState.lastMove.isCheck;
    const isCastling = matchState.lastMove.isCastling;
    const isCapture = Boolean(matchState.lastMove.capturedPieceType);

    if (isGameOver && gameoverAudioRef.current) {
      gameoverAudioRef.current.currentTime = 0;
      gameoverAudioRef.current.play().catch((err) => {
        console.error('Failed to play game over sound', err);
      });
    } else if (isCheck && checkAudioRef.current) {
      checkAudioRef.current.currentTime = 0;
      checkAudioRef.current.play().catch((err) => {
        console.error('Failed to play check sound', err);
      });
    } else if (isCastling && castleAudioRef.current) {
      castleAudioRef.current.currentTime = 0;
      castleAudioRef.current.play().catch((err) => {
        console.error('Failed to play castling sound', err);
      });
    } else if (isCapture && captureAudioRef.current) {
      captureAudioRef.current.currentTime = 0;
      captureAudioRef.current.play().catch((err) => {
        console.error('Failed to play capture sound', err);
      });
    } else if (moveAudioRef.current) {
      moveAudioRef.current.currentTime = 0;
      moveAudioRef.current.play().catch((err) => {
        console.error('Failed to play move sound', err);
      });
    }
  }, [game, matchState, enabled]);
}