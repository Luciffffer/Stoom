import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { toast } from 'sonner';
import {
  useCancelFriendRequest,
  useReceivedFriendRequests,
  useRespondFriendRequest,
  useSentFriendRequests,
} from '@/hooks/friends/use-friend-requests.ts';

export function FriendRequestList({
  searchQuery = '',
}: {
  searchQuery?: string;
}) {
  const {
    requests: receivedRequests,
    isLoading: isLoadingReceived,
    isError: isErrorReceived,
  } = useReceivedFriendRequests();
  const {
    requests: sentRequests,
    isLoading: isLoadingSent,
    isError: isErrorSent,
  } = useSentFriendRequests();

  if (isErrorReceived || isErrorSent) {
    toast.error('Failed to load friend requests. Please try again later.');
  }

  const skeletonsReceived = Array.from({ length: 4 }).map((_, index) => (
    <FriendCard key={index} variant="received-request" shouldShowSkeleton />
  ));

  const skeletonsSent = Array.from({ length: 4 }).map((_, index) => (
    <FriendCard key={index} variant="sent-request" shouldShowSkeleton />
  ));

  const respondMutation = useRespondFriendRequest();
  const cancelMutation = useCancelFriendRequest();

  const filteredReceivedRequests = receivedRequests?.filter(req =>
    req.senderUsername.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const filteredSentRequests = sentRequests?.filter(req =>
    req.receiverUsername.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const received =
    filteredReceivedRequests?.map(req => (
      <FriendCard
        key={req.requestId}
        userId={req.senderId}
        username={req.senderUsername}
        avatarUrl={req.senderAvatarUrl}
        avatarFrameUrl={req.senderAvatarFrameUrl}
        variant="received-request"
        shouldShowSkeleton={false}
        onAccept={() =>
          respondMutation.mutate(
            {
              requestId: req.requestId,
              status: 'ACCEPTED' as const,
            },
            {
              onSuccess: () =>
                toast.success(`Accepted request from ${req.senderUsername}`),
              onError: () => toast.error('Failed to accept request'),
            }
          )
        }
        onDecline={() =>
          respondMutation.mutate(
            {
              requestId: req.requestId,
              status: 'REJECTED' as const,
            },
            {
              onSuccess: () =>
                toast.success(`Declined request from ${req.senderUsername}`),
              onError: () => toast.error('Failed to decline request'),
            }
          )
        }
      />
    )) ?? [];

  const sent =
    filteredSentRequests?.map(req => (
      <FriendCard
        key={req.requestId}
        userId={req.receiverId}
        username={req.receiverUsername}
        avatarUrl={req.receiverAvatarUrl}
        avatarFrameUrl={req.receiverAvatarFrameUrl}
        variant="sent-request"
        shouldShowSkeleton={false}
        onCancel={() =>
          cancelMutation.mutate({
            requestId: req.requestId,
          })
        }
      />
    )) ?? [];

  const isEmptyReceived =
    !isLoadingReceived && !isErrorReceived && received.length === 0;

  const isEmptySent = !isLoadingSent && !isErrorSent && sent.length === 0;

  return (
    <div className="flex flex-col gap-y-8">
      <SocialPanelSection title="Incoming requests">
        {isLoadingReceived || isErrorReceived ? (
          skeletonsReceived
        ) : isEmptyReceived ? (
          <p className="text-sm text-muted-foreground">No received requests.</p>
        ) : (
          received
        )}
      </SocialPanelSection>

      <SocialPanelSection title="Outgoing requests">
        {isLoadingSent || isErrorSent ? (
          skeletonsSent
        ) : isEmptySent ? (
          <p className="text-sm text-muted-foreground">No sent requests.</p>
        ) : (
          sent
        )}
      </SocialPanelSection>
    </div>
  );
}
