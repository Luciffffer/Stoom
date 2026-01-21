import { Skeleton } from '@/components/ui/skeleton.tsx';
import { useLeaveLobby, useLobby } from '@/hooks/use-lobby.ts';
import { toSentenceCase } from '@/lib/strings.ts';
import { RippleButton } from '@/components/ui/ripple-button.tsx';
import { useNavigate } from 'react-router';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button.tsx';
import { Link2 } from 'lucide-react';
import { LobbyInviteFriendDialog } from '@/components/layout/lobby/lobby-invite-friend-dialog.tsx';

interface LobbyHeaderProps {
  gameId: string;
}

export function LobbyHeader({ gameId }: LobbyHeaderProps) {
  const { lobby, isLoading } = useLobby(gameId, true);

  const { leaveLobbyMutation } = useLeaveLobby(gameId);

  const navigate = useNavigate();

  const handleLeaveLobby = () => {
    leaveLobbyMutation(undefined, {
      onSuccess: () => navigate(`/games/${gameId}`),
      onError: () => toast.error('Failed to leave lobby. Please try again.'),
    });
  };

  const handleCopyInvite = async () => {
    if (!lobby?.inviteCode) return;

    try {
      const url = new URL(window.location.href);
      url.searchParams.set('lobby', lobby.inviteCode);

      await navigator.clipboard.writeText(url.toString());
      toast.success('Invite copied to clipboard');
    } catch {
      toast.error('Failed to copy invite');
    }
  };

  return (
    <div className="flex flex-col gap-4 w-full xl:grid xl:grid-cols-3 items-center lg:gap-6">
      {isLoading || !lobby ? (
        <>
          <Skeleton className="h-10 w-52" />
          <Skeleton className="h-10 w-40 hidden xl:block" />
        </>
      ) : (
        <>
          <h1 className="text-2xl font-bold sm:text-3xl">
            {toSentenceCase(lobby?.type || '')} lobby
          </h1>
          <h1 className="text-2xl font-bold sm:text-3xl xl:text-center">
            {toSentenceCase(gameId)}
          </h1>
        </>
      )}

      <div className="flex flex-col gap-3 sm:flex-row sm:gap-4 xl:justify-end">
        {isLoading ? (
          <Skeleton className="h-9 w-full sm:w-28" />
        ) : (
          <RippleButton
            variant="destructive"
            onClick={handleLeaveLobby}
            disabled={lobby?.status != 'PREGAME'}
            className="w-full sm:w-auto"
          >
            Leave lobby
          </RippleButton>
        )}

        {lobby?.type === 'PRIVATE' && (
          <>
            <LobbyInviteFriendDialog gameId={gameId} />
            <Button
              variant="secondary"
              onClick={handleCopyInvite}
              className="w-full sm:w-auto"
            >
              <Link2 />
              Copy invite link
            </Button>
          </>
        )}
      </div>
    </div>
  );
}
