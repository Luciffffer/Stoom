import { FriendsMenu } from '@/components/layout/social/friends/friends-menu.tsx';
import { FriendsList } from '@/components/layout/social/friends/friends/friends-list.tsx';
import { useState } from 'react';
import { FriendRequestList } from '@/components/layout/social/friends/requests/friend-request-list.tsx';
import { PlayerSearchList } from '@/components/layout/social/friends/player-search-list.tsx';
import { useReceivedFriendRequests, useSentFriendRequests } from '@/hooks/friends/use-friend-requests';

export function Friends() {
  const [activeTab, setActiveTab] = useState<'friends' | 'requests' | 'add'>(
    'friends'
  );
  const [searchQuery, setSearchQuery] = useState('');
  const { requests: receivedRequests } = useReceivedFriendRequests();
  const { requests: sentRequests } = useSentFriendRequests();

  const totalRequestCount = (receivedRequests?.length ?? 0) + (sentRequests?.length ?? 0);

  const handleTabChange = (tab: 'friends' | 'requests' | 'add') => {
    setActiveTab(tab);
    setSearchQuery('');
  };

  const handleSearch = (query: string) => {
    setSearchQuery(query);
  };

  return (
    <>
      <FriendsMenu
        activeTab={activeTab}
        setActiveTab={handleTabChange}
        friendRequestCount={totalRequestCount}
        onSearch={handleSearch}
      />
      {activeTab === 'friends' && <FriendsList searchQuery={searchQuery} />}
      {activeTab === 'requests' && (
        <FriendRequestList searchQuery={searchQuery} />
      )}
      {activeTab === 'add' && <PlayerSearchList searchQuery={searchQuery} />}
    </>
  );
}
