import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';

const onlineFriends = [
  {
    username: 'Alice',
    avatarUrl: 'https://github.com/alice.png',
  },
  {
    username: 'Bob',
    avatarUrl: 'https://github.com/homy.png',
  },
  {
    username: 'mousiee',
    avatarUrl: 'https://github.com/mouse.png',
  },
  {
    username: 'Pinkgamer123',
    avatarUrl: 'https://github.com/pink.png',
  },
];

const offlineFriends = [
  {
    username: 'Charlie',
    avatarUrl: 'https://github.com/charlie.png',
  },
  {
    username: 'Diana',
    avatarUrl: 'https://github.com/diana.png',
  },
];

export function FriendsList() {
  return (
    <div className="flex flex-col gap-y-8">
      <SocialPanelSection title="Online friends">
        {onlineFriends.map(f => (
          <FriendCard
            key={f.username}
            username={f.username}
            avatarUrl={f.avatarUrl}
            shouldShowSkeleton={true}
          />
        ))}
      </SocialPanelSection>

      <SocialPanelSection title="Offline friends">
        {offlineFriends.map(f => (
          <FriendCard
            key={f.username}
            username={f.username}
            avatarUrl={f.avatarUrl}
            shouldShowSkeleton={true}
          />
        ))}
      </SocialPanelSection>
    </div>
  );
}
