import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { useLobby } from '@/hooks/use-lobby.ts';
import { toast } from 'sonner';
import type { Game } from '@/model/game.ts';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';

import { useState } from 'react';
import { Button } from '@/components/ui/button.tsx';
import { DifficultyPicker } from '@/components/layout/lobby/ai/difficulty-picker.tsx';

interface AILobbyProps {
  game: Game;
  onClose: () => void; // pass dialog close handler
}

export function AILobby({ game, onClose }: AILobbyProps) {
  const { isErrorAddingLobby, createLobbyError, leaveLobbyMutation } =
    useLobby();
  const [difficulty, setDifficulty] = useState<'easy' | 'normal' | 'hard'>(
    'easy'
  );
  const [lobbyState, setLobbyState] = useState<
    'difficultySelect' | 'lobbyScreen'
  >('difficultySelect');

  if (isErrorAddingLobby) {
    toast.error(`${createLobbyError?.response?.data.message}`);
  }

  return (
    <>
      {lobbyState === 'difficultySelect' && (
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
              onClick={() => setLobbyState('lobbyScreen')}
            >
              Confirm difficulty
            </Button>
          </DialogFooter>
        </>
      )}

      {lobbyState === 'lobbyScreen' && (
        <div className="">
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
                name="Mr Beast"
              />
              <div className="text-4xl font-bold text-primary-foreground">
                VS
              </div>
              <LobbyPlayerCard imageUrl="/img/robot.jpg" name="AI" />
            </div>
          </DialogDescription>
          <DialogFooter className="flex justify-between gap-2">
            <Button
              variant="destructive"
              onClick={() => {
                onClose(); // close dialog immediately
                leaveLobbyMutation();
              }}
            >
              Leave Lobby
            </Button>
            <Button
              className="flex-1"
              onClick={() => setLobbyState('lobbyScreen')}
            >
              Play game
            </Button>
          </DialogFooter>
        </div>
      )}
    </>
  );
}
