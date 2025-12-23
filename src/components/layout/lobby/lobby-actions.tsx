import { useLobby, useUpdatePlayerReadyStatus } from '@/hooks/use-lobby.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { RippleButton } from '@/components/ui/ripple-button.tsx';
import { toast } from 'sonner';
import { useContext } from 'react';
import securityContext from '@/context/security/security-context.ts';
import { Spinner } from '@/components/ui/spinner.tsx';

interface LobbyActionsProps {
  gameId: string;
}

export function LobbyActions({ gameId }: LobbyActionsProps) {
  const { lobby, isLoading } = useLobby(gameId, true);

  const { loggedInUser } = useContext(securityContext);

  const {
    updateReadyStatusMutation,
    isError: isErrorUpdatingReadyStatus,
    error: updatingReadyStatusError,
  } = useUpdatePlayerReadyStatus(gameId);

  const currentPlayer = lobby?.humanPlayers?.find(
    p => p.playerId === loggedInUser?.id
  );

  if (isErrorUpdatingReadyStatus) {
    toast.error(
      updatingReadyStatusError?.response?.data.message ||
        'Failed to update ready status. Please try again later.'
    );
  }

  return (
    <div className="flex flex-wrap items-center justify-center gap-8 py-8">
      {isLoading || !lobby ? (
        <>
          <Skeleton className="h-10 w-28" />
          <Skeleton className="h-10 w-28" />
        </>
      ) : (
        <>
          {lobby?.status === 'PREGAME' && (
            <RippleButton
              variant={currentPlayer?.isReady ? 'secondary' : 'default'}
              onClick={() => {
                const readyStatus = currentPlayer?.isReady;
                if (readyStatus !== undefined) {
                  updateReadyStatusMutation(!readyStatus);
                }
              }}
            >
              {currentPlayer?.isReady ? 'Not ready' : 'Ready up'}
            </RippleButton>
          )}
        </>
      )}
      {lobby?.status === 'START_REQUESTED' && (
        <div
          role="status"
          aria-live="polite"
          className="flex items-center gap-3"
        >
          <Spinner className="w-8 h-8 text-primary" />
          <span className="text-sm">Loading game…</span>
        </div>
      )}
    </div>
  );
}
