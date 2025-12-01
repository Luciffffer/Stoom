import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { toast } from 'sonner';
import { useFriends } from '@/hooks/friends/useFriends.ts';
import type { JSX } from 'react';

export function FriendsList() {
  const { friends, isLoading, isError } = useFriends();

  if (isError) {
    toast.error('Failed to load friends. Please try again later.');
  }

  const skeletons = Array.from({ length: 8 }).map((_, index) => (
    <FriendCard key={index} variant="default" shouldShowSkeleton />
  ));

  const offlineFriends =
    friends?.map(f => (
      <FriendCard
        key={f.username}
        userId={f.userId}
        username={f.username}
        avatarUrl={f.avatarUrl}
        shouldShowSkeleton={false}
        onRemoveFriend={() => {console.log("remove friend" + f.userId)}}
      />
    )) ?? [];

  // todo
  const onlineFriends: JSX.Element[] = [];

  const isEmptyOnline =
    !isLoading && !isError && onlineFriends && onlineFriends.length === 0;
  const isEmptyOffline =
    !isLoading && !isError && offlineFriends && offlineFriends.length === 0;

  return (
    <div className="flex flex-col gap-y-8">
      <SocialPanelSection title="Online friends">
        {isLoading || isError ? (
          skeletons
        ) : isEmptyOnline ? (
          <p className="text-sm text-muted-foreground">No friends online.</p>
        ) : (
          onlineFriends
        )}
      </SocialPanelSection>

      <SocialPanelSection title="Offline friends">
        {isLoading || isError ? (
          skeletons
        ) : isEmptyOffline ? (
          <p className="text-sm text-muted-foreground">No offline friends.</p>
        ) : (
          offlineFriends
        )}
      </SocialPanelSection>
    </div>
  );
}
