import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';

const incomingRequests = [
  {
    username: 'Eve',
    avatarUrl: 'https://github.com/eve.png',
  },
  {
    username: 'Frank',
    avatarUrl: 'https://github.com/frank.png',
  },
];

const outgoingRequests = [
  {
    username: 'Grace',
    avatarUrl: 'https://github.com/grace.png',
  },
  {
    username: 'Henry',
    avatarUrl: 'https://github.com/henry.png',
  },
];

export function FriendRequestList() {
  return (
    <div className="flex flex-col gap-y-8">
      <SocialPanelSection title="Incoming requests">
        {incomingRequests.map(req => (
          <FriendCard
            key={req.username}
            username={req.username}
            avatarUrl={req.avatarUrl}
            variant="incoming-request"
            shouldShowSkeleton={true}
            onAccept={() => console.log('Accept', req.username)}
            onDecline={() => console.log('Decline', req.username)}
          />
        ))}
      </SocialPanelSection>

      <SocialPanelSection title="Outgoing requests">
        {outgoingRequests.map(req => (
          <FriendCard
            key={req.username}
            username={req.username}
            avatarUrl={req.avatarUrl}
            variant="outgoing-request"
            shouldShowSkeleton={true}
            onCancel={() => console.log('Cancel', req.username)}
          />
        ))}
      </SocialPanelSection>
    </div>
  );
}
