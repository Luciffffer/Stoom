import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { toast } from 'sonner';
import { useIncomingFriendRequests } from '@/hooks/friends/useIncomingFriendRequests.ts';
import type { JSX } from 'react';

export function FriendRequestList() {
  const { requests, isLoading, isError } = useIncomingFriendRequests();

  if (isError) {
    toast.error('Failed to load friend requests. Please try again later.');
  }

  const skeletons = Array.from({ length: 4 }).map((_, index) => (
    <FriendCard key={index} variant="incoming-request" shouldShowSkeleton />
  ));

  console.log('requests', requests);

  const incoming =
    requests?.map(req => (
      <FriendCard
        key={req.requestId}
        username={req.senderUsername}
        avatarUrl={req.senderAvatarUrl}
        variant="incoming-request"
        shouldShowSkeleton={false}
        onAccept={() => console.log('Accept', req.senderUsername)}
        onDecline={() => console.log('Decline', req.senderUsername)}
      />
    )) ?? [];

  // Outgoing // todo
  const outgoing: JSX.Element[] = [];

  const isEmptyIncoming = !isLoading && !isError && incoming.length === 0;

  const isEmptyOutgoing = !isLoading && !isError && outgoing.length === 0;

  return (
    <div className="flex flex-col gap-y-8">
      <SocialPanelSection title="Incoming requests">
        {isLoading || isError ? (
          skeletons
        ) : isEmptyIncoming ? (
          <p className="text-sm text-muted-foreground">No incoming requests.</p>
        ) : (
          incoming
        )}
      </SocialPanelSection>

      <SocialPanelSection title="Outgoing requests">
        {isLoading || isError ? (
          skeletons
        ) : isEmptyOutgoing ? (
          <p className="text-sm text-muted-foreground">No outgoing requests.</p>
        ) : (
          outgoing
        )}
      </SocialPanelSection>
    </div>
  );
}
