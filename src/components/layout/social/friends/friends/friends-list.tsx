import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { toast } from 'sonner';
import { useFriends } from '@/hooks/friends/use-friends.ts';
import { type JSX, useContext } from 'react';
import { useUnfriend } from '@/hooks/friends/use-unfriend.ts';
import { useCreateConversation } from '@/hooks/chat/use-conversations.ts';
import SecurityContext from '@/context/security/security-context.ts';
import type { NewConversationDto } from '@/model/chat/conversation.ts';

interface FriendsListProps {
  onOpenNewConversation: (conversationId: string) => void;
}

export function FriendsList({ onOpenNewConversation }: FriendsListProps) {
  const { friends, isLoading, isError } = useFriends();
  const unfriendMutation = useUnfriend();
  const { loggedInUser } = useContext(SecurityContext);

  console.log('fetched friends:', friends);

  if (isError) {
    toast.error('Failed to load friends. Please try again later.');
  }

  const skeletons = Array.from({ length: 8 }).map((_, index) => (
    <FriendCard key={index} variant="default" shouldShowSkeleton />
  ));

  const { mutate: createConversation, isPending } = useCreateConversation();

  function handleSendMessage(otherUserId: string) {
    console.log('Attempting to create conversation with:', otherUserId);

    const currentUserId = loggedInUser?.id;
    if (!currentUserId) {
      return;
    }

    const newConversationData: NewConversationDto = {
      type: 'DIRECT',
      participantIds: [currentUserId, otherUserId],
    };

    // Call the mutation function
    createConversation(newConversationData, {
      onSuccess: newConversation => {
        onOpenNewConversation(newConversation.id);
      },
      onError: error => {
        toast.error('Failed to start conversation. Please try again.');
        console.error('Error creating conversation:', error);
      },
    });
  }

  const offlineFriends =
    friends?.map(f => (
      <FriendCard
        key={f.username}
        userId={f.userId}
        username={f.username}
        avatarUrl={f.avatarUrl}
        shouldShowSkeleton={false}
        onRemoveFriend={() =>
          unfriendMutation.mutate({ friendshipId: f.friendshipId })
        }
        onSendMessage={() => handleSendMessage(f.userId)}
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
