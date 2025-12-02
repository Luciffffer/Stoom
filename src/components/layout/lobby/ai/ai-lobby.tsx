import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { useAddAiPlayer, useLobby, useStartGame } from '@/hooks/use-lobby.ts';
import type { Game } from '@/model/game.ts';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';
import { useState } from 'react';
import { Button } from '@/components/ui/button.tsx';
import { DifficultyPicker } from '@/components/layout/lobby/ai/difficulty-picker.tsx';
import { usePlayers } from '@/hooks/use-players.ts';
import { toast } from 'sonner';
import { Spinner } from '@/components/ui/spinner';

interface AILobbyProps {
  game: Game;
}

export function AILobby({ game }: AILobbyProps) {
  const { lobby } = useLobby(game.id);
  const { startGameMutation } = useStartGame(game.id);
  const { addAiPlayerMutation } = useAddAiPlayer(game.id);

  const { players, isError: hasPlayersError } = usePlayers(
    lobby?.playerIds ?? []
  );

  // Currently hardcoded to 1 player
  const player1Name = players?.[0]?.username ?? 'Loading...';

  // Handle player fetch errors
  if (hasPlayersError) {
    toast.error('Failed to load players');
  }

  const [difficulty, setDifficulty] = useState<'easy' | 'normal' | 'hard'>(
    'easy'
  );
  const [lobbyState, setLobbyState] = useState<
    'difficultySelect' | 'lobbyScreen'
  >(lobby?.status !== 'PREGAME' ? 'lobbyScreen' : 'difficultySelect');

  return (
    <>
      {lobbyState === 'difficultySelect' && lobby?.status === 'PREGAME' && (
        <>
          <DialogHeader>
            <DialogTitle>Choose AI difficulty</DialogTitle>
            <DialogDescription className="pb-6">
              Select the difficulty level for your AI opponent
            </DialogDescription>
          </DialogHeader>

          <DialogDescription>
            <DifficultyPicker
              difficulty={difficulty}
              onDifficultyChange={value => setDifficulty(value)}
            />
          </DialogDescription>

          <DialogFooter>
            <Button
              className="w-full"
              onClick={() => {
                addAiPlayerMutation();
                setLobbyState('lobbyScreen');
              }}
            >
              Confirm difficulty
            </Button>
          </DialogFooter>
        </>
      )}

      {lobbyState === 'lobbyScreen' && (
        <div>
          <DialogHeader>
            <DialogTitle>AI Lobby - {game.gameSpecs.title}</DialogTitle>
            <DialogDescription>
              You are about to play against an AI opponent on {difficulty}{' '}
              difficulty.
            </DialogDescription>
          </DialogHeader>

          <DialogDescription className="pb-5">
            <div className="flex items-center justify-center gap-8 py-8">
              <LobbyPlayerCard
                imageUrl="https://c.files.bbci.co.uk/017d/live/8703abf0-2180-11ef-9628-ff2abcc9602e.jpg"
                name={player1Name}
              />
              <div className="text-4xl font-bold text-primary-foreground">
                VS
              </div>
              <LobbyPlayerCard imageUrl="/img/robot.jpg" name="AI" />
            </div>
          </DialogDescription>
          <DialogFooter className="flex justify-between gap-2">
            {lobby?.status === 'PREGAME' && (
              <Button className="flex-1" onClick={() => startGameMutation()}>
                Play game
              </Button>
            )}

            {lobby?.status === 'START_REQUESTED' && (
              <Button className="flex-1" disabled>
                <Spinner />
                Starting game...
              </Button>
            )}

            {lobby?.status === 'INGAME' && (
              <Button className="flex-1" onClick={() => alert('giga pudi')}>
                Join game
              </Button>
            )}
          </DialogFooter>
        </div>
      )}
    </>
  );
}
