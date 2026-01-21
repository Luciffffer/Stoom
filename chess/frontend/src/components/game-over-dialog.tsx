import { useMatch } from '@/contexts/match';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogTitle,
} from './ui/dialog';
import type { MatchResult } from '@/models/match-state';
import {
  AlertTriangle,
  BrickWall,
  ChessKnight,
  Crosshair,
  HandFist,
  HandHelping,
  RotateCcwSquare,
  TimerOff,
  Trophy,
} from 'lucide-react';
import type { ReactNode } from 'react';
import { EloChange } from './elo-change';

function getGameOverMessage(
  matchResult: MatchResult,
  didPlayerWin: boolean
): {
  title: string;
  message: string;
  icon: ReactNode;
  color: string;
} {
  if (matchResult.reason === 'SERVER_ERROR') {
    return {
      title: 'Server Error',
      message: 'The game ended due to a server error. Please try again later.',
      icon: <AlertTriangle className="text-orange-200" />,
      color: 'orange',
    };
  }

  if (matchResult.draw) {
    switch (matchResult.reason) {
      case 'STALEMATE':
        return {
          title: 'Stalemate',
          message: 'Game drawn by stalemate. No legal moves available.',
          icon: <BrickWall className="text-blue-100" />,
          color: 'blue',
        };
      case 'INSUFFICIENT_MATERIAL':
        return {
          title: 'Insufficient Material',
          message:
            'You both ran out of material to checkmate. Drawn by insufficient material.',
          icon: <ChessKnight className="text-blue-100" />,
          color: 'blue',
        };
      case 'THREEFOLD_REPETITION':
        return {
          title: 'Threefold Repetition',
          message:
            'You both repeated the same position three times. Drawn by threefold repetition.',
          icon: <RotateCcwSquare className="text-blue-100" />,
          color: 'blue',
        };
      case 'FIFTY_MOVE_RULE':
        return {
          title: 'Fifty-Move Rule',
          message:
            'No pawn movement or captures in the last fifty moves. Drawn by fifty-move rule.',
          icon: <RotateCcwSquare className="text-blue-100" />,
          color: 'blue',
        };
      default:
        return {
          title: 'Draw',
          message: 'The game ended in a draw.',
          icon: <AlertTriangle className="text-blue-100" />,
          color: 'blue',
        };
    }
  } else {
    if (didPlayerWin) {
      switch (matchResult.reason) {
        case 'CHECKMATE':
          return {
            title: 'Checkmate!',
            message:
              'Congratulations! You checkmated your opponent and won the game.',
            icon: <Trophy className="text-foreground" />,
            color: 'green',
          };
        case 'RESIGNATION':
          return {
            title: 'Resignation',
            message:
              'Congratulations! Your opponent resigned. You won the game.',
            icon: <Trophy className="text-foreground" />,
            color: 'green',
          };
        case 'TIMEOUT':
          return {
            title: 'Timeout',
            message:
              'Congratulations! Your opponent ran out of time. You won the game.',
            icon: <Trophy className="text-foreground" />,
            color: 'green',
          };
        case 'ABANDONMENT':
          return {
            title: 'Abandonment',
            message:
              'Congratulations! Your opponent abandoned the game. You won the game.',
            icon: <Trophy className="text-foreground" />,
            color: 'green',
          };
      }
    } else {
      switch (matchResult.reason) {
        case 'CHECKMATE':
          return {
            title: 'You were checkmated',
            message: 'You were checkmated. Better luck next time!',
            icon: <Crosshair className="text-red-100" />,
            color: 'red',
          };
        case 'RESIGNATION':
          return {
            title: 'You resigned',
            message: 'You resigned from the game. Better luck next time!',
            icon: <HandHelping className="text-red-100" />,
            color: 'red',
          };
        case 'TIMEOUT':
          return {
            title: 'You ran out of time',
            message: 'You ran out of time. Better luck next time!',
            icon: <TimerOff className="text-red-100" />,
            color: 'red',
          };
        case 'ABANDONMENT':
          return {
            title: 'You abandoned the game',
            message: 'You abandoned the game.',
            icon: <HandFist className="text-red-100" />,
            color: 'red',
          };
      }
    }
  }

  return {
    title: 'Game Over',
    message: 'The game has ended.',
    icon: <AlertTriangle className="text-orange-100" />,
    color: 'orange',
  };
}

function GameOverDialog() {
  const { matchState, color } = useMatch();

  const isAnyPlayerAi =
    matchState?.whitePlayer.isAi || matchState?.blackPlayer.isAi;

  const player =
    color === 'WHITE' ? matchState?.whitePlayer : matchState?.blackPlayer;

  const didPlayerWin =
    (color === 'WHITE' && matchState?.matchResult?.winner === 'WHITE') ||
    (color === 'BLACK' && matchState?.matchResult?.winner === 'BLACK');

  const messageContent = getGameOverMessage(
    matchState!.matchResult!,
    didPlayerWin
  );

  return (
    <Dialog defaultOpen={true}>
      <DialogContent className="w-xs border-foreground/20 text-center bg-muted">
        <DialogTitle className="text-2xl font-heading">
          {matchState?.matchResult?.draw
            ? 'Draw'
            : didPlayerWin
            ? 'You won'
            : 'You lost'}
        </DialogTitle>
        <div
          className={`flex justify-center py-4 bg-${messageContent.color}-950/20 -mx-6 **:animate-caret-blink 
            **:repeat-1 flex-col items-center gap-3`}
        >
          <div
            className={`flex justify-center items-center bg-${messageContent.color}-500/10 rounded-full p-2 w-fit`}
          >
            <div
              className={`flex justify-center p-6 items-center *:w-16 *:h-16 
                ${`bg-${messageContent.color}-500/20`} rounded-full delay-100! *:delay-300!`}
            >
              {messageContent.icon}
            </div>
          </div>
          <h2
            className={`font-heading text-lg text-${messageContent.color}-100 font-bold`}
          >
            {messageContent.title}
          </h2>
        </div>
        {!isAnyPlayerAi && (
          <>
            <EloChange player={player} />
          </>
        )}
        <DialogDescription className="text-foreground text-sm">
          {messageContent.message}
        </DialogDescription>
      </DialogContent>

      {/* For tailwind color imports */}
      <div
        className="bg-blue-500/20 bg-blue-500/10 bg-blue-950/20
        bg-red-500/20 bg-red-500/10 bg-red-950/20
        bg-green-500/20 bg-green-500/10 bg-green-950/20
        bg-orange-500/20 bg-orange-500/10 bg-orange-950/20"
      ></div>
    </Dialog>
  );
}

export default GameOverDialog;
