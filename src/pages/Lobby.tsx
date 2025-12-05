import { toast } from 'sonner';
import { useParams } from 'react-router';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';
import { Button } from '@/components/ui/button.tsx';
import { Link2 } from 'lucide-react';
import { useLobby } from '@/hooks/use-lobby.ts';
import { usePlayers } from '@/hooks/use-players.ts';

function GameDetail() {
  const { id } = useParams();

  const { lobby, isError } = useLobby(id!, true);

  const { players, isError: hasPlayersError } = usePlayers(
    lobby?.playerIds ?? []
  );

  if (isError) {
    toast.error('Failed to load game details. Please try again later.');
  }

  if (hasPlayersError) {
    toast.error('Failed to load players. Please try again later.');
  }

  const maxPlayers = lobby?.maxPlayers ?? 0;
  const filledCount = players?.length ?? 0;
  const emptySlots = Math.max(0, maxPlayers - filledCount);

  return (
    <>
      <div className="px-6 mt-9 pb-24">
        <section className="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-7 gap-12 lg:gap-6 ">
          <div className="lg:col-span-7">
            <div className="flex items justify-between gap-6">
              <h1 className="text-3xl font-bold">Lobby</h1>
              <div className="flex justify-end gap-6">
                <Button variant="destructive"> Leave lobby</Button>
                {lobby?.type === 'PRIVATE' && (
                  <Button variant="secondary">
                    <Link2 />
                    Copy link
                  </Button>
                )}
              </div>
            </div>
            <div className="flex flex-wrap items-center justify-center gap-8 py-8 mt-6">
              {players?.map(player => (
                <LobbyPlayerCard
                  key={player.id}
                  imageUrl="https://c.files.bbci.co.uk/017d/live/8703abf0-2180-11ef-9628-ff2abcc9602e.jpg"
                  name={player.username}
                  ready={true} // Randomly set ready status for demo
                />
              ))}

              {Array.from({ length: emptySlots }).map((_, i) => (
                <LobbyPlayerCard
                  key={`slot-${i}`}
                  imageUrl="https://c.files.bbci.co.uk/017d/live/8703abf0-2180-11ef-9628-ff2abcc9602e.jpg"
                  name="loading"
                  ready={false}
                />
              ))}
            </div>
            <div className="flex flex-wrap items-center justify-center gap-8 py-8">
              <Button>Play game</Button>
              <Button variant="secondary">Ready up</Button>
            </div>
          </div>
        </section>
      </div>
    </>
  );
}

export default GameDetail;
