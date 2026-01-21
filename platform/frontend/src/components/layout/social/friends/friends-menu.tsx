import { UserRound, UserRoundPlus } from 'lucide-react';
import { Badge } from '@/components/ui/badge.tsx';
import { SocialSearchBar } from '@/components/layout/social/social-searchbar.tsx';

interface FriendsMenuProps {
  activeTab: 'friends' | 'requests' | 'add';
  setActiveTab: (tab: 'friends' | 'requests' | 'add') => void;
  friendRequestCount?: number;
  onSearch?: (query: string) => void;
}

export function FriendsMenu({
  activeTab,
  setActiveTab,
  friendRequestCount,
  onSearch,
}: FriendsMenuProps) {
  const toggleFriendRequests = () => {
    setActiveTab(activeTab === 'requests' ? 'friends' : 'requests');
  };

  const toggleAdd = () => {
    setActiveTab(activeTab === 'add' ? 'friends' : 'add');
  };

  return (
    <div className="flex justify-between items-center gap-3 mb-5">
      <SocialSearchBar
        placeholder={
          activeTab === 'friends'
            ? 'Search friends...'
            : activeTab === 'requests'
              ? 'Search friend requests...'
              : 'Search users...'
        }
        onSearch={onSearch}
      />
      {/* Friend Requests toggle with badge */}
      <div className="relative cursor-pointer" onClick={toggleFriendRequests}>
        <UserRound
          size={22}
          strokeWidth={1.5}
          className={`transition ${
            activeTab === 'requests' ? 'text-primary' : 'text-muted-foreground'
          }`}
        />

        {friendRequestCount && friendRequestCount > 0 && (
          <Badge
            className=" absolute -top-2 -right-2 w-4.5  h-4.5 rounded-full px-1 font-mono text-[12px] select-none  tabular-nums"
            variant="destructive"
          >
            {friendRequestCount}
          </Badge>
        )}
      </div>

      {/* Add friend toggle */}
      <UserRoundPlus
        size={27}
        strokeWidth={1.4}
        className={`cursor-pointer transition ${
          activeTab === 'add' ? 'text-primary' : 'text-muted-foreground'
        }`}
        onClick={toggleAdd}
      />
    </div>
  );
}
